package com.it.zuiwen.ui;

import java.awt.*;
import java.awt.geom.*;
import static com.it.zuiwen.ui.Ink.*;

/** 意图、状态和牌面共享的徽记，按战斗画布分辨率绘制。 */
final class BattleGlyph {
    private static final Color DARK=c(0x170f23);
    static Color tone(String glyph){
        return switch(glyph){
            case "broken","sword","double","reflect" -> c(0xff705e);
            case "fire" -> c(0xff9b3f);
            case "poison","heal" -> c(0x98e764);
            case "mark","mirror" -> c(0xd28cff);
            case "guard","ward","frost","ice" -> c(0x7cdfff);
            default -> c(0xffd775);
        };
    }
    private static void enamel(Graphics2D g,Shape shape,Color color){
        line(g,DARK,5,shape);
        fill(g,grad(-17,color.brighter(),36,color.darker()),shape);
        line(g,color.brighter(),1.3f,shape);
    }
    private static void blade(Graphics2D g,Color tint){
        enamel(g,poly(-4,8,-4,-15,0,-23,4,-15,4,8),tint);
        fill(g,BONE,poly(-3,-14,0,-21,0,6,-3,6));
        enamel(g,poly(-11,4,0,7,11,4,9,10,2,11,2,19,-2,19,-2,11,-9,10),GOLD);
        gem(g,0,9,4,tint);
    }
    static void draw(Graphics2D canvas,String glyph,int x,int y,double scale){
        var g=(Graphics2D)canvas.create();
        g.translate(x,y);g.scale(scale,scale);
        var tint=tone(glyph);
        switch(glyph){
            case "sword","double" -> {
                if(glyph.equals("double")){
                    g.rotate(.78);blade(g,tint.darker());g.rotate(-.78);
                }
                g.rotate(-.78);blade(g,tint);
            }
            case "guard","ward","reflect","broken" -> {
                enamel(g,poly(0,-18,16,-12,13,7,0,19,-13,7,-16,-12),tint);
                fill(g,alpha(DARK,.55),poly(0,-13,11,-9,9,5,0,13,-9,5,-11,-9));
                if(glyph.equals("broken"))fill(g,DARK,poly(6,-20,-3,-4,4,-5,-9,16,-4,2,-11,3));
                else if(glyph.equals("reflect"))fill(g,BONE,poly(0,-10,9,2,3,0,3,7,-3,7,-3,0,-9,2));
                else gem(g,0,-1,glyph.equals("ward")?8:5,BONE);
            }
            case "fire" -> {
                var p=new Path2D.Double();
                p.moveTo(-4,-22);p.curveTo(2,-4,-19,-9,-15,7);
                p.curveTo(-11,23,13,22,16,5);p.quadTo(18,-3,11,-11);
                p.quadTo(12,-4,7,-2);p.quadTo(10,-14,-4,-22);
                enamel(g,p,c(0xff592d));
                fill(g,tint,poly(-10,9,-2,-11,1,4,9,-2,7,13,-2,17));
                gem(g,-1,10,7,BONE);
            }
            case "poison" -> {
                enamel(g,poly(-16,-9,-9,-16,8,-16,16,-9,15,6,8,9,7,16,-7,16,-8,9,-15,6),tint);
                for(int s:new int[]{-1,1})fill(g,DARK,poly(s*13,-6,s*3,-2,s*3,4,s*10,4));
                rect(g,DARK,-2,10,4,7);
            }
            case "frost","ice" -> {
                if(glyph.equals("ice"))enamel(g,poly(0,-21,17,-10,14,12,0,20,-14,12,-17,-10),tint.darker());
                for(int j=0;j<6;j++){
                    fill(g,glyph.equals("ice")?BONE:tint,poly(-2,0,-2,-9,-7,-15,-2,-13,0,-21,2,-13,7,-15,2,-9,2,0));
                    g.rotate(Math.PI/3);
                }
                gem(g,0,0,5,BONE);
            }
            case "flag" -> {
                line(g,GOLD,4,new Line2D.Double(-11,-17,-11,17));
                enamel(g,poly(-9,-16,16,-12,10,-3,16,6,-9,2),tint);
            }
            case "heal" -> enamel(g,poly(-5,-16,5,-16,5,-5,16,-5,16,5,5,5,5,16,-5,16,-5,5,-16,5,-16,-5,-5,-5),tint);
            case "mirror" -> {
                enamel(g,poly(0,-20,14,-4,8,13,0,19,-11,8,-13,-4),tint);
                fill(g,BONE,poly(0,-18,-2,1,-11,-4));
                fill(g,alpha(DARK,.5),poly(0,17,-2,1,12,-4));
            }
            case "mark" -> {
                enamel(g,poly(-20,0,-9,-11,0,-14,10,-10,20,0,9,10,0,13,-10,10),tint);
                fill(g,DARK,new Ellipse2D.Double(-9,-10,18,20));gem(g,0,0,6,BONE);
            }
            default -> {
                enamel(g,poly(0,-20,5,-6,18,0,5,6,0,20,-5,6,-18,0,-5,-6),tint);
                gem(g,0,0,7,BONE);
            }
        }
        g.dispose();
    }
}

