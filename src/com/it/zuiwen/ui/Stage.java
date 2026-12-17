package com.it.zuiwen.ui;

import java.awt.*;
import java.awt.geom.*;
import static com.it.zuiwen.ui.Ink.*;
import static java.lang.Math.*;

/** 远景鸟群、山雾、近处的火盆和飘烬只读动画时钟。 */
final class Stage {
    private static final Color FLAME=c(0xff6317);
    static void draw(Graphics2D world,Art art,Chapter chapter,double time,double track,double dark) {
        int pan=(int)(track*9+sin(time/4600)*3);
        if(chapter!=Chapter.BELL){
            int height=chapter==Chapter.FROST?704:651;
            SceneCache.draw(world,art.stages[chapter.ordinal()],-20+pan,-14,1480,height);
            rect(world,c(0x090d17),0,height-14,1440,824-height);
            rect(world,grad(0,alpha(NIGHT,.94),165,alpha(NIGHT,0)),0,0,1440,165);
            rect(world,grad(382,alpha(NIGHT,0),249,c(0x090d17)),0,382,1440,428);
            weather(world,chapter,time,488);
            if(dark>0)rect(world,alpha(c(0x160e23),dark),-24,-20,1488,830);
            return;
        }
        SceneCache.draw(world,art.sky,-20+pan,-14,1480,826);
        for(int i=0;i<8;i++) {
            double phase=(time/22300+.29+i*.147)%1;
            int x=(int)(1300-phase*1220+pan*.6);
            int y=(int)(126+(i*137%55)+17*sin(phase*7+i));
            double wing=sin(time/(114.+i*3)+i*5);
            Graphics2D bird=(Graphics2D)world.create();
            bird.translate(x,y);bird.rotate(.18*sin(i+phase*14));
            double size=.45+(i%3)*.18;
            bird.scale(size,size);
            Path2D p=new Path2D.Double();
            p.moveTo(-15,wing*10);p.quadTo(-5,-4,0,0);p.quadTo(6,-6,15,wing*10-1);
            p.quadTo(7,-2,0,4);p.quadTo(-8,-2,-15,wing*10);
            fill(bird,alpha(NIGHT,.78*sin(PI*phase)),p);bird.dispose();
        }
        for(int i=0;i<7;i++){
            double phase=(time/24500+i*.153)%1;
            Graphics2D mist=(Graphics2D)world.create();
            mist.translate(1540*phase-80-pan,336+i*14);
            mist.scale(1,.079+.009*i);
            glow(mist,0,0,240,alpha(c(0xffdec0),.24*sin(PI*phase)));
            mist.dispose();
        }
        leaves(world,time);
        rect(world,grad(0,alpha(NIGHT,.89),165,alpha(NIGHT,0)),0,0,1440,165);
        rect(world,grad(410,alpha(NIGHT,0),310,c(0x0a0c13)),0,410,1440,400);
        if(dark>0)rect(world,alpha(c(0x180d21),dark),-24,-20,1488,830);
        for(int i=0;i<55;i++){
            double phase=(time*(.000057+i%4*.000032)+i*.139)%1;
            int x=(int)((i*159.37+sin(time/850+i)*27+phase*119+1440)%1440);
            int y=616-(int)(phase*478);
            double a=(.56+.44*sin(i*27+time/770))*sin(phase*PI);
            if(i%3==0)glow(world,x,y,9,alpha(FLAME,a));
            fill(world,alpha(i%3==0?GOLD:FLAME,a),poly(x,y,x+3,y-5-i%5,x+2,y+1,x-2,y+4));
        }
    }

    static void weather(Graphics2D g,Chapter ch,double ms,int height){
        boolean frost=ch==Chapter.FROST;
        Color color=Chronicle.tint(ch);
        for(int i=0;i<(frost?114:55);i++){
            double f=(ms*(.000081+i%7*.000023)+i*.253)%1;
            int x=(int)((i*113.7+98*sin(i+ms/3700)+1540-f*182)%1440);
            int y=(int)(height*(frost?f:1-f));
            double opacity=sin(f*PI)*(.33+.4*(i%4)/3);
            if(frost){
                int r=i%3+2;
                line(g,alpha(Color.WHITE,opacity),r*.48f,new Line2D.Double(x,y,x-r,y+r*1.5));
            }else{
                glow(g,x,y,12,alpha(color,opacity*.72));
                gem(g,x,y,2+i%3,alpha(i%4==0?GOLD:color,opacity));
            }
        }
    }

    private static void leaves(Graphics2D g,double time){
        for(int i=0;i<18;i++){
            double age=(time/(5100.+i*132)+i*.386)%1;
            double roll=age*11+i*1.71;
            int x=(int)(i*91+age*350+sin(roll)*55)%1500-28;
            int y=(int)(age*498+sin(roll*2)*12);
            Graphics2D leaf=(Graphics2D)g.create();
            leaf.translate(x,y);leaf.rotate(roll*.67);
            leaf.scale(1,.28+.72*abs(sin(roll)));
            fill(leaf,alpha(i%3==0?c(0xffc158):c(0xc64219),.91*sin(age*PI)),
                 poly(-12,1,-4,-3,-3,-7,1,-4,10,-3,6,0,9,4,-4,3));
            leaf.dispose();
        }
    }

    static void dust(Graphics2D g,int x,int dir,double progress,Color color) {
        if(progress<=0||progress>=1)return;
        for(int i=0;i<19;i++) {
            int px=x+dir*(int)((i*53%173+20)*progress)+i%5*9;
            int py=461-(int)((i*61%74+8)*4*progress*(1-progress));
            int r=2+i%4;
            fill(g,alpha(i%4==0?color:c(0x5c3430),1-progress),poly(px-r,py,px+2,py-r,px+r,py+r));
        }
    }
    static void dissolve(Graphics2D g,int x,double fall) {
        if(fall<=0||fall>=1)return;
        for(int i=0;i<93;i++) {
            int px=x+(i*137%195)-97+(int)(fall*(51+sin(i)*94));
            int py=460-i*49%240-(int)(fall*fall*(83+i%7*17));
            int r=2+i%6;
            fill(g,alpha(i%3==0?FLAME:NIGHT,sin(fall*PI)),poly(px-r,py,px+1,py-r,px+r,py+2,px,py+r));
        }
    }
}
