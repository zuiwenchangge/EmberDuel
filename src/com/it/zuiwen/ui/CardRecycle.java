package com.it.zuiwen.ui;

import java.awt.*;
import java.awt.geom.Path2D;
import static java.lang.Math.*;
import static com.it.zuiwen.ui.Ink.*;

/** 时间相对最后一次命中。只记录演出用的数量和轨迹，不接触真实牌序和随机数。 */
final class CardRecycle {
    private static final int FROM=CardDiscard.PILE_X,TO=CardDeal.PILE_X,Y=CardDiscard.PILE_Y;
    private static final Color MINT=c(0x5dffab),LIME=c(0xcaff54),LIGHT=c(0xfff9a9);
    final int oldDraw,start,end;
    private final int[] launch,land;

    CardRecycle(int oldDraw,int count,int wait){
        this.oldDraw=oldDraw;
        start=max(wait,oldDraw*CardDeal.STAGGER);
        launch=new int[count];
        land=new int[count];
        int last=0;
        // 大牌组加密间隔，避免动画时长随牌数无限增长。
        double step=min(34,295./max(1,count-1));
        for(int i=0;i<count;i++){
            launch[i]=start+(int)round(i*step);
            land[i]=launch[i]+435+i*29%67;
            last=max(last,land[i]);
        }
        end=last;
    }
    int launched(int age){
        int n=0;
        for(int t:launch)if(age>=t)n++;
        return n;
    }
    int arrived(int age){
        int n=0;
        for(int t:land)if(age>=t)n++;
        return n;
    }

    private static double x(double u){return FROM+(TO-FROM)*u;}
    private static double y(int i,double u){
        double height=164+i*3%4*26+i*13%17;
        return Y-4*u*(1-u)*(height+(i*37%91-45)*(2*u-1));
    }
    private static double progress(double t){return t*(.82+.18*t);}

    private static void ribbon(Graphics2D g,int i,double head,double tail,double width,Color color,double opacity){
        var path=new Path2D.Double();
        path.moveTo(x(tail),y(i,tail));
        for(int k=1;k<=24;k++){
            double f=(12-abs(k-12))/12.;
            double u=tail+(head-tail)*f;
            double spread=width*f*sqrt(1-.93*pow(f,8));
            path.lineTo(x(u),y(i,u)+(k<=12?-1:1)*spread);
        }
        path.closePath();
        fill(g,new GradientPaint((float)x(tail),0,alpha(color,0),
                (float)x(head),0,alpha(color,opacity)),path);
    }
    private static void trail(Graphics2D g,int i,double t,double intensity){
        double head=progress(min(1,t)),tail=progress(max(0,t-.35));
        double strength=intensity*clamp((1.35-t)/.35);
        ribbon(g,i,head,tail,29,MINT,.15*strength);
        ribbon(g,i,head,tail,18,c(0x28ed78),.36*strength);
        ribbon(g,i,head,tail,9,LIME,.58*strength);
        ribbon(g,i,head,tail,3,LIGHT,.9*strength);
        for(int k=0;k<13;k++){
            double lag=(k*7+i*3)%13*.026+.018;
            if(t<=lag||t-lag>=1)continue;
            double u=progress(t-lag);
            double drift=sin(i*53+k*17)*lag*97;
            gem(g,(int)x(u),(int)(y(i,u)+drift),k%5==0?3:2,
                    alpha(k%2==0?LIGHT:MINT,strength*(1-lag*2.3)));
        }
    }
    private static void card(Graphics2D g,int i,double t){
        double u=progress(t),px=x(u),py=y(i,u);
        glow(g,(int)px,(int)py,39,alpha(LIME,.63));
        var q=(Graphics2D)g.create();
        q.translate(px,py);
        double slope=(y(i,u+.01)-y(i,u-.01))/(x(u+.01)-x(u-.01));
        q.rotate(atan(slope)+.15*sin(i*3.8+t*8));
        double size=.72+.28*sin(PI*t);
        q.scale(size,size*(.91+.09*cos(10*t+i)));
        var back=cut(-21,-15,42,30,3);
        fill(q,grad(-15,c(0x185458),30,c(0x10172e)),back);
        line(q,NIGHT,4,back);
        line(q,LIME,2,back);
        line(q,alpha(MINT,.65),1,cut(-17,-11,34,22,2));
        icon(q,"crest",0,0,.62,GOLD);
        q.dispose();
    }
    void draw(Graphics2D g,int age){
        if(age<start||age>=end+180)return;
        double intensity=min(1,15./land.length);
        int latest=-200;
        for(int i=0;i<land.length;i++){
            double t=(age-launch[i])/(double)(land[i]-launch[i]);
            if(t>0&&t<1.35)trail(g,i,t,intensity);
            if(land[i]<=age)latest=max(latest,land[i]);
        }
        if(age<launch[launch.length-1]+100)
            glow(g,FROM,Y,60,alpha(MINT,.48*clamp((launch[launch.length-1]+100-age)/100.)));
        if(age-latest<160){
            double f=1-(age-latest)/160.;
            glow(g,TO,Y,76,alpha(LIME,.74*f));
            for(int k=0;k<8;k++){
                double a=k*PI/4+.3;
                gem(g,TO+(int)(cos(a)*(68-36*f)),Y+(int)(sin(a)*(57-29*f)),3,alpha(LIGHT,f));
            }
        }
        for(int i=0;i<land.length;i++)
            if(age>=launch[i]&&age<land[i])card(g,i,(age-launch[i])/(double)(land[i]-launch[i]));
    }
}
