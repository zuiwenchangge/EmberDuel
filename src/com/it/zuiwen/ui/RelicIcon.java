package com.it.zuiwen.ui;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import static com.it.zuiwen.ui.Ink.*;

/** 顶栏下的只读图标。直接命中画布坐标，不抢走卡牌和地图的键盘焦点。 */
final class RelicIcon {
    private static final Color DEEP=c(0x101423);
    private record Entry(BufferedImage icon,String name,String type,String effect,Color rim,boolean spent){}
    static void raid(Graphics2D g,RaidView v,Art art,int y,int step){
        var r=v.motion==null?v.r:v.motion.scene;
        var entries=new ArrayList<Entry>();
        entries.add(new Entry(art.talents[r.job],HeroSelect.TALENTS[r.job],"职业天赋  ·  "+Raid.JOBS[r.job],r.talent(),GOLD,false));
        for(var item:r.kit.worn){
            int tier=RaidFind.tier(item);
            boolean spent=item.code==4&&r.kit.spent;
            entries.add(new Entry(art.loot(item),item.name,RaidFind.QUALITY[tier]+
                (item.physical?"  ·  实体遗物":"  ·  临时遗物")+(spent?"  ·  本局已消耗":""),item.desc,RaidFind.COLOR[tier],spent));
        }
        row(g,v.ui,entries,y,step,v.motion==null&&!v.guide&&v.pending==null&&!v.ui.busy);
    }
    static void classic(Graphics2D g,GamePanel ui,Art art){
        var entries=new ArrayList<Entry>();
        for(var item:Loadout.Item.values()){
            if(item.relic()&&ui.d.kit.active(item))
                entries.add(new Entry(art.treasures[item.ordinal()],item.title,"遗物  ·  生效中",item.effect,GOLD,false));
        }
        if(ui.d.seal)entries.add(new Entry(art.seal,"余辉印","遗物  ·  生效中","每次进食回复 5 蓝量",GOLD,false));
        row(g,ui,entries,96,53,ui.screen==GamePanel.Screen.PLAY&&!ui.intro);
    }
    private static void row(Graphics2D g,GamePanel ui,ArrayList<Entry> entries,int y,int step,boolean active){
        if(entries.isEmpty())return;
        int start=step<40?12:18,end=start+entries.size()*step;
        boolean floating=ui.screen==GamePanel.Screen.RAID&&(ui.raid.battle()||ui.raid.motion!=null);
        if(!floating)rect(g,new GradientPaint(end-step/2,0,alpha(DEEP,.68),end+41,0,alpha(DEEP,0)),0,y-step/2-2,end+41,step+4);
        int hover=-1;
        for(int i=0;i<entries.size();i++){
            var entry=entries.get(i);
            int left=start+i*step,x=left+step/2;
            boolean hot=active&&ui.pointerX>=left&&ui.pointerX<left+step&&Math.abs(ui.pointerY-y)<step/2;
            if(floating)glow(g,x,y,step*2/3,alpha(DEEP,.88));
            if(hot){
                hover=i;
                glow(g,x,y,step,alpha(entry.rim,.64));
                gem(g,x,y+step/2+1,4,entry.rim);
            }
            int d=hot?step:step-6;
            var layer=(Graphics2D)g.create();
            if(entry.spent)layer.setComposite(AlphaComposite.SrcOver.derive(.43f));
            layer.drawImage(entry.icon,x-d/2,y-d/2,d,d,null);
            layer.dispose();
        }
        if(hover<0)return;
        var entry=entries.get(hover);
        // 战斗提示放到双方之间，避免盖住角色脸部和敌方意图。
        boolean combat=ui.screen==GamePanel.Screen.PLAY||ui.raid.battle();
        int x=combat?525:Math.max(14,start+hover*step-26),top=y+step/2+10;
        var panel=cut(x,top,390,161,14);
        line(g,alpha(Color.BLACK,.42),7,panel);
        fill(g,grad(top,c(0x252440),161,c(0x0d1120)),panel);
        line(g,entry.rim,1.5f,panel);
        g.drawImage(entry.icon,x+17,top+10,62,62,null);
        text(g,entry.name,x+221,top+27,KAI,26,entry.rim);
        text(g,entry.type,x+221,top+57,UI,17,entry.spent?c(0xff9888):BONE);
        rule(g,x+195,top+81,167);
        RaidText.effect(g,entry.effect,x+195,top+119,350,60,19,true);
    }
}
