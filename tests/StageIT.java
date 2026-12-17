package com.it.zuiwen.ui;

import javax.swing.SwingUtilities;
import java.awt.image.BufferedImage;
import java.util.function.Consumer;
import java.awt.Graphics2D;
import static com.it.zuiwen.ui.Preview.*;

public class StageIT {
    // 只读不透明的模型像素，避免把脚下投影当成鞋底。
    static int clearance(Consumer<Graphics2D> pose){
        var image=new BufferedImage(750,Stage.RAID_FLOOR+30,BufferedImage.TYPE_INT_ARGB);
        var g=image.createGraphics();
        pose.accept(g);
        g.dispose();
        for(int y=image.getHeight()-1;y>=0;y--)
            for(int x=0;x<image.getWidth();x++)
                if((image.getRGB(x,y)>>>24)>238)return Stage.RAID_FLOOR-1-y;
        throw new AssertionError("模型未绘制");
    }
    static void footing(){
        int floor=Stage.RAID_FLOOR,size=Stage.HERO_SIZE;
        var art=ui.arena.art;
        for(int job=0;job<3;job++){
            var hero=art.attacks[job];
            int gap=clearance(g->hero.idle(g,300,floor,size));
            check(job==2?gap>=10&&gap<=30:Math.abs(gap)<=3);
            if(job==2)continue;
            for(int age:new int[]{58,117,177,248,338,458,530})
                check(Math.abs(clearance(g->hero.draw(g,300,floor,size,age)))<=3);
            for(int age:new int[]{10,80,143,200})
                check(Math.abs(clearance(g->hero.react(g,300,floor,size,age,false,false,false)))<=3);
        }
        for(int id:new int[]{0,1,2,5,6,7,8,11}){
            var enemy=art.monsters[id];
            check(Math.abs(clearance(g->enemy.draw(g,375,floor,Stage.MONSTER_SIZE,0,false,false,false,false)))<=3);
        }
    }
    static void run() throws Exception {
        ui=example();
        footing();
        ui.showScreen(GamePanel.Screen.RAID);
        ui.reduced=false;
        var v=ui.raid;
        var colors=new java.util.HashSet<Integer>();
        for(int i=0;i<3;i++){
            v.r=MotionIT.battle(new int[]{1,0,2}[i],new int[]{7,1,3}[i]);
            v.r.map=i;
            var f=v.r.route.fight;
            f.enemyHp=f.enemyMax;
            v.refresh();
            check(v.battle());
            snap("stage-"+i,1440);
            snap("small-"+i,960);
            int floor=frame(1440).getRGB(720,Stage.RAID_FLOOR);
            check(colors.add(floor));
            DiscardIT.begin(0);
            check(frame(1440).getRGB(720,Stage.RAID_FLOOR)==floor);
            ui.tick(248);
            snap("hit-"+i,960);
            ui.tick(1200);
            check(v.motion==null);
        }
        ui.tower=new Tower("落日旅人",new int[]{6,10,4},new java.util.Random(8),Loadout.Job.ROGUE);
        ui.tower.enter(0);
        ui.d=ui.tower.duel;
        ui.showScreen(GamePanel.Screen.PLAY);
        snap("classic",1440);
    }
    public static void main(String[] args)throws Exception{
        SwingUtilities.invokeAndWait(()->{
            try{run();}catch(Exception e){throw new RuntimeException(e);}
        });
    }
}
