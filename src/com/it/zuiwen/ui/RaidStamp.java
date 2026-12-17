package com.it.zuiwen.ui;

import java.awt.*;
import java.awt.geom.*;
import static com.it.zuiwen.ui.Ink.*;

/** 远征手绘图章。卷轴和图例共用同一组剪影与镂空。 */
enum RaidStamp {
    MIST("未知",0x8e6122), FIGHT("战斗",0x432e26), LOOT("物资",0x295668),
    FLAME("篝火",0xa13921), GOLDEN("商店",0x586129), STRANGER("旅人",0x355268),
    ELITE("精英",0x742444), HUNT("追猎",0x9c2d28), LOCK("锁门",0x75442b),
    SHRINE("祭坛",0x5a427b), GATE("传送阵",0x086c70), TENT("营地",0x175e4f),
    LORD("首领",0x69211b), START("入口",0x3b3532);

    final String name;
    final Color ink;
    RaidStamp(String name,int rgb){this.name=name;ink=c(rgb);}
    static RaidStamp of(String name){
        for(var mark:values())if(mark.name.equals(name))return mark;
        return MIST;
    }
    private static Shape oval(int x,int y,int w,int h){return new Ellipse2D.Double(x,y,w,h);}
    private static void stroke(Graphics2D g,Color c,float w,int... points){
        g.setColor(c);g.setStroke(new BasicStroke(w,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
        Polygon p=poly(points);g.drawPolyline(p.xpoints,p.ypoints,p.npoints);
    }
    void draw(Graphics2D canvas,int x,int y,double scale,Color paper){
        Graphics2D g=(Graphics2D)canvas.create();
        g.translate(x,y);g.scale(scale,scale);
        Color k=ink;
        switch(this){
            case MIST->{
                fill(g,k,oval(-17,-17,34,34));
                var hook=new Path2D.Double();hook.moveTo(-6,-6);
                hook.curveTo(-5,-15,8,-13,6,-5);hook.curveTo(5,0,0,-2,0,4);
                line(g,paper,4.8f,hook);fill(g,paper,oval(-3,7,6,6));
            }
            case FIGHT,ELITE,HUNT->{
                if(this==ELITE){
                    for(int sign:new int[]{-1,1}){
                        g.scale(sign,1);
                        fill(g,k,poly(8,-8,12,-17,22,-21,16,-12,23,-13,20,-3,12,3));
                        g.scale(sign,1);
                    }
                    fill(g,k,poly(-8,-12,0,-22,8,-12,0,-8));
                }
                fill(g,k,poly(-17,-15,-7,-10,0,-12,7,-10,17,-15,14,-4,17,6,10,12,5,12,0,18,-5,12,-10,12,-17,6,-14,-4));
                for(int sign:new int[]{-1,1}){
                    g.scale(sign,1);
                    fill(g,paper,poly(2,0,12,-5,9,3,4,4));
                    fill(g,paper,poly(5,7,10,6,6,11));
                    g.scale(sign,1);
                }
                if(this==HUNT)stroke(g,paper,2,-3,-9,0,-4,3,-9);
                if(this==ELITE)gem(g,0,-10,4,paper);
            }
            case LOOT->{
                fill(g,k,poly(-20,-5,-15,-13,15,-13,20,-5,18,13,-18,13));
                stroke(g,paper,2,-19,-2,19,-2);
                for(int dx:new int[]{-12,12})stroke(g,paper,2,dx+dx/-4,-12,dx,-5,dx,11);
                gem(g,0,0,7,k);gem(g,0,0,4,paper);
            }
            case FLAME->{
                stroke(g,k,4,-14,16,13,10);stroke(g,k,4,14,16,-13,10);
                var f=new Path2D.Double();f.moveTo(-5,8);f.curveTo(-19,3,-8,-5,-11,-10);
                f.curveTo(-7,-10,-6,-7,-6,-5);f.curveTo(-1,-10,2,-13,0,-21);
                f.curveTo(9,-15,4,-8,8,-5);f.lineTo(11,-11);f.curveTo(15,-2,14,4,5,8);
                f.curveTo(8,2,4,1,2,-7);f.curveTo(0,0,-6,1,-5,8);fill(g,k,f);
            }
            case GOLDEN->{
                fill(g,k,poly(-9,-17,0,-14,11,-18,6,-9,-6,-9));
                fill(g,k,poly(-6,-7,6,-7,15,2,17,12,9,16,-10,16,-17,12,-14,1));
                gem(g,0,5,8,paper);gem(g,0,5,4,k);
            }
            case STRANGER->{
                fill(g,k,poly(-18,11,-12,3,-10,-6,-5,-15,6,-18,14,-15,8,-12,13,3,18,11,0,17));
                fill(g,paper,poly(-9,1,0,-9,9,1,4,8,0,10,-4,8));
                fill(g,k,oval(-6,-2,12,9));gem(g,0,12,2,paper);
            }
            case LOCK->{
                line(g,k,4.5f,oval(-9,-16,18,22));
                fill(g,k,cut(-15,-4,30,21,4));fill(g,paper,oval(-4,0,8,8));
                fill(g,paper,poly(-3,12,0,3,3,12));
            }
            case SHRINE->{
                fill(g,k,poly(-19,18,-15,12,15,12,19,18));
                fill(g,k,poly(-8,10,-6,6,-15,2,15,2,6,6,8,10));
                gem(g,0,-9,10,k);gem(g,0,-9,4,paper);
                for(int dx:new int[]{-13,13})gem(g,dx,-5,3,k);
            }
            case GATE->{
                line(g,k,3,oval(-16,-16,32,32));
                for(int a=0;a<4;a++){gem(g,0,-16,5,k);g.rotate(Math.PI/2);}
                fill(g,k,poly(-10,9,-4,0,-10,-9,10,-9,4,0,10,9,0,6));
                gem(g,0,0,4,paper);
            }
            case TENT->{
                fill(g,k,poly(-21,14,-3,-11,6,-11,22,14,12,14,-3,-7,7,14,1,14,-4,3,-10,14));
                stroke(g,k,2.5f,-3,-10,-3,-21);fill(g,k,poly(-3,-21,12,-18,-3,-14));
            }
            case LORD->{
                fill(g,k,poly(-18,-12,-8,-4,0,-18,8,-4,18,-12,13,9,-13,9));
                gem(g,0,0,5,paper);stroke(g,k,4,-12,14,12,14);
            }
            case START->{
                fill(g,k,poly(-18,15,-18,-14,-12,-14,-12,-9,-7,-9,-7,-14,7,-14,7,-9,12,-9,12,-14,18,-14,18,15));
                fill(g,paper,oval(-7,-3,14,14));rect(g,paper,-7,4,14,11);
            }
        }
        g.dispose();
    }
}
