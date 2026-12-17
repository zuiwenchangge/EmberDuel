package com.it.zuiwen.ui;

import java.awt.*;
import java.awt.geom.*;
import static com.it.zuiwen.ui.Ink.*;

/** 用同一组轮廓绘制珍宝缩略图和鉴定大图。 */
final class RelicIcon {
    private static Shape oval(int x,int y,int w,int h){return new Ellipse2D.Double(x,y,w,h);}
    private static void jewel(Graphics2D g,Color col,int x,int y,int radius){
        var p=poly(x,y-radius,x+radius,y,x,y+radius,x-radius,y);
        fill(g,grad(y-radius,BONE,2*radius,col.darker()),p);
        fill(g,col,poly(x,y+radius,x+radius,y,x,y-radius));
        fill(g,alpha(NIGHT,.45),poly(x,y+radius,x+radius,y,x,y));
        line(g,GOLD,1.3f,p);
    }
    static void draw(Graphics2D canvas,RaidItem i,int x,int y,int d,Color col){
        var g=(Graphics2D)canvas.create();
        g.translate(x,y);g.scale(d/100.,d/100.);
        Color ink=c(0x2a1925);
        var metal=new GradientPaint(-36,-20,c(0xb07535),28,37,c(0xffde90),true);
        var stone=grad(-34,col.brighter(),66,col.darker().darker());
        int id=i.code>0?i.code:1+RaidFind.tier(i)*3;
        if(id<=3)metal=new GradientPaint(-40,-20,c(0x7e8395),30,25,BONE,true);
        g.rotate((id%3-1)*.12);
        Shape p=switch(id){
            case 1,2,7->oval(-37,-37,74,74);
            case 4,18->oval(-30,-40,60,80);
            case 5,17->poly(-41,-38,0,7,41,-38,29,0,0,42,-29,0);
            case 8,9->poly(-11,-39,11,-39,11,-16,29,-5,34,25,20,38,-20,38,-34,25,-29,-5,-11,-16);
            case 10->poly(-35,-35,35,-35,27,-5,7,10,6,30,25,35,25,41,-25,41,-25,35,-6,30,-7,10,-27,-5);
            case 11,15->cut(-39,-30,78,63,12);
            case 13->poly(-4,46,-5,-7,-23,-25,0,-46,23,-25,5,-7,4,46);
            case 16->poly(-43,-25,-20,-7,0,-38,20,-7,43,-25,32,30,-32,30);
            case 19->poly(-39,40,-39,-6,-28,-6,-28,-36,0,-46,28,-36,28,-6,39,-6,39,40,24,40,24,30,-24,30,-24,40);
            case 20->poly(0,42,-43,-6,-39,-30,-17,-39,0,-22,17,-39,39,-30,43,-6);
            default->poly(0,-45,31,-15,22,28,0,44,-22,28,-31,-15);
        };
        line(g,ink,7,p);
        boolean mineral=switch(id){case 3,4,6,8,9,12,14,18,20,21->true;default->false;};
        fill(g,mineral?stone:metal,p);
        line(g,BONE,2,p);
        if(id==7||id<=2){
            line(g,ink,2,oval(-30,-30,60,60));
            for(int k=0;k<12;k++){g.rotate(Math.PI/6);gem(g,0,-26,2,ink);}
        }
        if(id==15||id==11||id==16||id==19)rect(g,ink,-32,14,64,4);
        if(id==8||id==9)rect(g,GOLD,-15,-37,30,8);
        if(id==14||id==21){
            for(int k=0;k<8;k++){g.rotate(Math.PI/4);jewel(g,col,0,34,10);}
        }
        if(id==12||id==3||id==20)fill(g,alpha(BONE,.3),poly(0,-32,12,-4,0,32,-11,-9));
        jewel(g,mineral?col.brighter():col,0,id==13?-25:id==10?-16:0,id==13?12:16);
        line(g,alpha(BONE,.95),2,new Line2D.Double(16,-30,16,-14));
        line(g,alpha(BONE,.95),2,new Line2D.Double(9,-22,23,-22));
        g.dispose();
    }
}
