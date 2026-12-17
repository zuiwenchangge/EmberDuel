package com.it.zuiwen.ui;

import java.awt.*;
import java.awt.geom.*;
import static com.it.zuiwen.ui.Ink.*;

/** 地图、图例和路线选择共用同一组路标。 */
enum MapMark {
    SWORD("战斗",0x432e26), FORGE("熔炉",0x923e20), WELL("灵泉",0x145273),
    HERBS("药师",0x136248), BELL("残钟",0x835516), COOK("守夜人",0x873c3a),
    WOLF("霜狼",0x443571), ELITE("精英",0x80203b), BOSS("首领",0x69211b);
    final String label;
    final Color color;
    private static final Color DARK=RoutePaper.PAPER;
    MapMark(String label,int tint){this.label=label;color=c(tint);}

    static MapMark of(Tower.Node node){
        if(Duel.isBoss(node.foe()))return BOSS;
        if(Duel.isElite(node.foe()))return ELITE;
        return node.event()==null?SWORD:valueOf(node.event().name());
    }

    void draw(Graphics2D base,int x,int y,double size){
        Graphics2D g=(Graphics2D)base.create();
        g.translate(x,y);g.scale(size,size);
        switch(this){
            case SWORD -> icon(g,"sword",0,0,1,color);
            case BOSS -> icon(g,"crown",0,0,1,color);
            case FORGE -> {
                fill(g,color,poly(-14,-6,4,-6,4,-9,13,-9,13,-1,8,-1,5,3,5,6,11,9,11,11,-8,11,-8,9,-2,6,-2,2,-10,-1));
                gem(g,-5,-11,3,BONE);
            }
            case WELL -> {
                Path2D drop=new Path2D.Double();drop.moveTo(0,-15);
                drop.curveTo(-2,-10,-10,-3,-10,3);drop.curveTo(-10,16,10,16,10,3);
                drop.curveTo(10,-3,2,-10,0,-15);fill(g,color,drop);
                line(g,DARK,2,new Arc2D.Double(-6,-3,12,11,180,74,Arc2D.OPEN));
            }
            case HERBS -> {
                rect(g,color,-6,-12,12,3);
                line(g,color,2,poly(-3,-8,-3,-4,-10,5,-8,11,8,11,10,5,3,-4,3,-8));
                fill(g,color,poly(-7,3,6,1,10,6,8,11,-8,11,-10,6));
                gem(g,9,-7,3,BONE);
            }
            case BELL -> {
                fill(g,color,poly(-12,7,-12,5,-9,2,-8,-6,-4,-10,4,-10,8,-6,9,2,12,5,12,7));
                fill(g,color,new Ellipse2D.Double(-3,8,6,5));gem(g,0,-11,3,color);
                line(g,DARK,1.7f,new Line2D.Double(-5,1,-4,-5));
            }
            case COOK -> {
                fill(g,color,new Arc2D.Double(-13,-10,26,20,180,180,Arc2D.CHORD));
                rect(g,color,-6,10,12,2);
                for(int i=-1;i<=1;i++)line(g,color,1.8f,new CubicCurve2D.Double(i*6,-4,i*6+5,-8,i*6-4,-8,i*6,-13));
            }
            case WOLF -> {
                fill(g,color,poly(-12,-13,-4,-7,4,-7,12,-13,10,-2,13,3,7,5,2,13,-2,13,-7,5,-13,3,-10,-2));
                fill(g,DARK,poly(-3,7,3,7,0,11));
            }
            case ELITE -> {
                fill(g,color,poly(-15,-13,-8,-7,-5,-10,5,-10,8,-7,15,-13,13,-4,10,-1,10,5,5,8,5,13,-5,13,-5,8,-10,5,-10,-1,-13,-4));
                rect(g,DARK,-1,7,2,6);
            }
        }
        if(this==WOLF||this==ELITE)for(int s:new int[]{-1,1})
            fill(g,DARK,poly(8*s,-3,2*s,0,1*s,4,7*s,2));
        g.dispose();
    }
}
