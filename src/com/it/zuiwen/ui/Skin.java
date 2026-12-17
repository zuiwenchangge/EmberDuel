package com.it.zuiwen.ui;

import java.awt.*;
import java.awt.geom.*;
import static com.it.zuiwen.ui.Ink.*;

/** 共用的金饰、刻度与手绘边缘。所有坐标均为逻辑像素。 */
final class Skin {
    static final Color SAND=c(0xe4cdac), SHADOW=c(0x0c141c);

    /** 黎明印记。由新月、日芒和双翼组成，与钟塔的日食呼应。 */
    static void emblem(Graphics2D g,int x,int y,double scale){
        Graphics2D p=(Graphics2D)g.create();
        p.translate(x,y);p.scale(scale,scale);
        for(int side:new int[]{-1,1}){
            p.scale(side,1);
            for(int i=0;i<3;i++){
                int w=67-14*i,top=-16+i*12;
                fill(p,grad(top,GOLD,21,DULL),poly(17,top+5,w,top,w-13,top+6,22,top+10));
            }
            p.scale(side,1);
        }
        for(int i=0;i<16;i++){
            line(p,alpha(GOLD,.84),1.3f,new Line2D.Double(0,21,0,i%4==0?32:24));
            p.rotate(Math.PI/8);
        }
        fill(p,grad(-20,BONE,38,DULL),new Ellipse2D.Double(-19,-19,38,38));
        fill(p,c(0x0c2225),new Ellipse2D.Double(-15,-20,30,30));
        fill(p,BONE,poly(0,-16,3,-6,10,-4,3,-2,0,8,-3,-2,-10,-4,-3,-6));
        gem(p,0,28,4,GOLD);
        p.dispose();
    }

    static void ornament(Graphics2D g,int x,int y,int length) {
        for(int sign:new int[]{-1,1}){
            int end=x+sign*length, edge=x+sign*26;
            fill(g,new GradientPaint(edge,y,DULL,end,y,alpha(GOLD,0)),
                 poly(edge,y-1,end,y,edge,y+1));
            gem(g,x+sign*20,y,3,GOLD);
            gem(g,x+sign*11,y,2,DULL);
        }
        line(g,DULL,1,poly(x-7,y,x,y-7,x+7,y,x,y+7));
        gem(g,x,y,4,GOLD);
    }

    static void heading(Graphics2D g,String title,int y,double phase) {
        int radius=(int)(91+55*phase);
        for(int sign:new int[]{-1,1}){
            int x=720+sign*148;
            gem(g,x,y,5,GOLD);
            fill(g,new GradientPaint(x,y,GOLD,x+sign*radius,y,alpha(GOLD,0)),
                    poly(x+9*sign,y-1,x+sign*radius,y,x+9*sign,y+1));
        }
        text(g,title,720,y,BRUSH,56,BONE);
    }

    static void panel(Graphics2D g,double phase) {
        rect(g,alpha(c(0x040910),.68*phase),0,0,1440,810);
        Shape p=cut(359,98,722,614,25);
        line(g,alpha(Color.BLACK,.48),13,p);
        fill(g,grad(98,c(0x163238),545,c(0x09151c)),p);
        Shape clip=g.getClip();g.clip(p);
        glow(g,720,82,365,alpha(c(0x279180),.22));
        glow(g,720,670,370,alpha(c(0x364c5b),.19));
        g.setClip(clip);
        line(g,grad(98,GOLD,600,c(0x795936)),1.5f,p);
        line(g,alpha(GOLD,.23),1,cut(368,107,704,596,21));
        for(int sx:new int[]{-1,1})for(int sy:new int[]{-1,1}){
            Graphics2D a=(Graphics2D)g.create();
            a.translate(720+sx*359,405+sy*305);a.scale(-sx,-sy);
            fill(a,DULL,poly(0,92,1,26,26,1,92,0,32,4,4,32));
            fill(a,GOLD,poly(14,14,46,8,28,15,12,31));
            gem(a,18,18,6,GOLD);a.dispose();
        }
        ornament(g,720,116,246);
    }

    static void button(Graphics2D g,String title,int x,int y,int width,boolean main,boolean enabled,double hot) {
        int half=width/2;
        if(main) {
            if(enabled&&hot>.03)glow(g,x,y,146,alpha(c(0xff6615),.22*hot));
            Shape banner=poly(x-half,y,x-half+18,y-28,x+half-18,y-28,x+half,y,x+half-18,y+28,x-half+18,y+28);
            line(g,alpha(Color.BLACK,.75),6,banner);
            fill(g,enabled?grad(y-27,c(0xc95533),54,c(0x7d211d)):grad(y-27,c(0x34323a),54,NIGHT),banner);
            fill(g,alpha(GOLD,.075),poly(x-half+2,y,x-half+18,y-26,x+half-18,y-26,x+half-2,y,x,y-5));
            for(int side:new int[]{-1,1}){
                int end=x+side*half;
                line(g,alpha(GOLD,.82),1.2f,new Line2D.Double(end-side*9,y,end-side*23,y-22));
                line(g,alpha(GOLD,.82),1.2f,new Line2D.Double(end-side*9,y,end-side*23,y+22));
            }
            if(hot>0)fill(g,alpha(c(0xff9f53),.23*hot),banner);
            line(g,enabled?grad(y-28,BONE,56,DULL):grad(y-28,DULL,56,c(0x68594f)),1.6f,banner);
            for(int side:new int[]{-1,1}) {
                gem(g,x+side*(half-25),y,5,enabled?GOLD:DULL);
                rect(g,alpha(GOLD,.48),x-half+23,y+side*23,width-46,1);
                int tip=x+side*(half+4+(int)(hot*7));
                if(enabled)fill(g,GOLD,poly(tip,y-10,tip+side*7,y,tip,y+10,tip+side*2,y));
            }
            int size=27;
            while(size>15&&g.getFontMetrics(font(KAI,size)).stringWidth(title)>width-66)size--;
            text(g,title,x,y-1,KAI,size,enabled?BONE:c(0xb8a899));
        } else if(width<70){
            Shape disk=new Ellipse2D.Double(x-19,y-19,38,38);
            fill(g,alpha(GOLD,.05+hot*.23),disk);
            line(g,enabled?GOLD:alpha(DULL,.48),1.4f,disk);
            rect(g,enabled?BONE:c(0x837a70),x-7,y-1,14,2);
            if(title.equals("+"))rect(g,enabled?BONE:c(0x837a70),x-1,y-7,2,14);
        } else {
            Shape inset=cut(x-half,y-23,width,46,9);
            fill(g,grad(y-23,alpha(c(0x1e3a3e),.91),46,alpha(c(0x0b191f),.95)),inset);
            line(g,enabled?alpha(GOLD,.46+hot*.52):alpha(DULL,.28),1.15f,inset);
            if(hot>0) {
                for(int s:new int[]{-1,1}){
                    rect(g,new GradientPaint(x,y,alpha(GOLD,hot*.15),x+s*half,y,alpha(GOLD,0)),
                        s<0?x-half:x,y-22,half,44);
                    gem(g,x+s*(half-8-(int)(7*hot)),y,5,alpha(GOLD,hot));
                }
            }
            int size=20;
            while(size>14&&g.getFontMetrics(font(UI,size)).stringWidth(title)>width-34)size--;
            text(g,title,x,y-1,UI,size,enabled?(hot>.15?Color.WHITE:BONE):DULL);
        }
    }

    static void field(Graphics2D g,String label,int y,boolean active,boolean code) {
        int x=495,right=code?777:945;
        Shape box=cut(x,y-25,right-x,50,9);
        fill(g,grad(y-25,c(0x0a0e1b),50,active?c(0x322a48):c(0x1b2031)),box);
        line(g,alpha(active?GOLD:SAND,active?.96:.43),active?1.8f:1.2f,box);
        gem(g,x+3,y,active?6:4,active?GOLD:DULL);
        text(g,label,558,y-1,UI,19,active?GOLD:BONE);
        rect(g,alpha(DULL,.45),617,y-10,1,20);
    }

    static void sparks(Graphics2D g,double time,int base,int w) {
        for(int i=1;i<=61;i++) {
            double age=(time*(.000058+i%6*.000012)+i*.2543)%1;
            int x=(int)(base+(i*239%w)+Math.sin(i+age*5)*44+age*56);
            int y=(int)(809-age*(390+i*7%365));
            double brightness=Math.sin(age*Math.PI)*(.64+.31*Math.sin(i*51+time/370));
            glow(g,x,y,5+i%7,alpha(c(0xff450c),brightness*.56));
            fill(g,alpha(i%2==0?GOLD:c(0xff8c43),brightness),poly(x-1,y+3,x,y-2,x+2,y-4,x+1,y));
        }
    }
}
