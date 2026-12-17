package com.it.zuiwen.ui;

import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import static com.it.zuiwen.ui.Ink.*;
import static java.lang.Math.*;

final class Stage {
    private static final Color FLAME=c(0xff6317);
    static final int RAID_FLOOR=497, CLASSIC_FLOOR=466;
    static final int HERO_SIZE=269, MONSTER_SIZE=252;

    // 给回合牌和月牙分别留出空间。地面的后沿始终在双方站位之后。
    static void backdrop(Graphics2D g,Art art,int map,boolean raid){
        boolean moon=map==Chapter.NIGHT.ordinal();
        int y=moon?(raid?100:58):raid?59:0;
        int h=moon?665:raid?687:708;
        Color shade=c(0x090d17);
        rect(g,shade,0,0,1440,810);
        SceneCache.draw(g,art.stages[map],0,y,1440,h);
        if(y>0){
            // 向顶栏延伸原画，避免透出场景上沿的硬切线。
            var scene=art.stages[map];
            g.drawImage(scene,0,y,1440,0,0,0,scene.getWidth(),scene.getHeight()*y/h,null);
            if(moon)rect(g,grad(0,shade,y+10,alpha(shade,0)),0,0,1440,y+10);
        }
        rect(g,grad(0,alpha(shade,.28),405,alpha(shade,.14)),0,0,1440,810);
        int fade=raid?490:443;
        rect(g,grad(fade,alpha(shade,0),y+h-fade-6,shade),0,fade,1440,810-fade);
    }

    // 只在切图时扫描。姿势的水平支点与两脚投影中心分开，避免跨步时影子留在后脚。
    record Footprint(int sole,int left,int right){
        static Footprint measure(BufferedImage image,int anchor,int ground){
            int left=image.getWidth(),right=-1,sole=-1;
            for(int y=image.getHeight()-1;y>=max(0,ground-50);y--){
                int count=0,first=image.getWidth(),last=-1;
                for(int x=0;x<image.getWidth();x++){
                    if((image.getRGB(x,y)>>>24)<145)continue;
                    count++;
                    first=min(first,x);
                    last=x;
                }
                if(count<3)continue;
                if(sole<0)sole=y+1;
                left=min(left,first);
                right=max(right,last);
                if(sole-y>=14)break;
            }
            return sole<0?new Footprint(ground,anchor,anchor):new Footprint(sole,left,right);
        }

        void draw(Graphics2D g,int x,int base,double scale,double radius,boolean airborne){
            double span=(right-left)*scale,center=x+(left+right)*scale*.5;
            shadow(g,center,base,max(radius,span*.66+12),airborne?12:14,airborne?.44:.65);
            if(airborne)return;
            double pad=min(33,radius*.36);
            if(span>pad*2.5){
                shadow(g,x+left*scale+pad*.55,base,pad,5,.64);
                shadow(g,x+right*scale-pad*.55,base,pad,5,.64);
            }else shadow(g,center,base,pad*1.2,5,.64);
        }
    }

    private static void shadow(Graphics2D g,double x,int base,double radius,double height,double opacity){
        var a=(Graphics2D)g.create();
        a.translate(x,base-1);
        a.scale(radius,height);
        a.setPaint(new RadialGradientPaint(0,0,1,new float[]{0,.52f,1},
                new Color[]{alpha(Color.BLACK,opacity),alpha(Color.BLACK,opacity*.6),alpha(Color.BLACK,0)}));
        a.fill(new Ellipse2D.Double(-1,-1,2,2));
        a.dispose();
    }

    static void draw(Graphics2D world,Art art,Chapter chapter,double time,double dark) {
        backdrop(world,art,chapter.ordinal(),false);
        rect(world,grad(0,alpha(NIGHT,.8),145,alpha(NIGHT,0)),0,0,1440,145);
        if(dark>0)rect(world,alpha(c(0x160e23),dark),-24,-20,1488,830);
        if(chapter!=Chapter.BELL){
            weather(world,chapter,time,488);
            return;
        }
        leaves(world,time);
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
            int py=CLASSIC_FLOOR-(int)((i*61%74+8)*4*progress*(1-progress));
            int r=2+i%4;
            fill(g,alpha(i%4==0?color:c(0x5c3430),1-progress),poly(px-r,py,px+2,py-r,px+r,py+r));
        }
    }
    static void dissolve(Graphics2D g,int x,int base,double fall) {
        if(fall<=0||fall>=1)return;
        for(int i=0;i<93;i++) {
            int px=x+(i*137%195)-97+(int)(fall*(51+sin(i)*94));
            int py=base-i*49%240-(int)(fall*fall*(83+i%7*17));
            int r=2+i%6;
            fill(g,alpha(i%3==0?FLAME:NIGHT,sin(fall*PI)),poly(px-r,py,px+1,py-r,px+r,py+2,px,py+r));
        }
    }
}
