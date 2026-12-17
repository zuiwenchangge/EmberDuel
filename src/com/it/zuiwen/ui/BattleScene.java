package com.it.zuiwen.ui;

import java.awt.*;
import java.awt.geom.*;
import static java.lang.Math.*;
import static com.it.zuiwen.ui.Ink.*;

final class BattleScene {
    private static final Color[] LIT={c(0x75f5c3),c(0xffac69),c(0xd9aaff)};
    private static final Color[] BASE={c(0x116154),c(0x963e2a),c(0x543577)};
    private static final Color NIGHT=c(0x141123);

    static void air(Graphics2D canvas,int map,GamePanel ui){
        if(ui.reduced)return;
        double t=ui.clock/1000.;
        var g=(Graphics2D)canvas.create();
        g.clipRect(0,68,1440,430);
        if(map==0){
            int bob=720+(int)(7*sin(t*1.3));
            line(g,c(0x39212a),5,new Line2D.Double(720,246,bob,260));
            fill(g,c(0x47242a),new Ellipse2D.Double(bob-5,256,10,10));
            glow(g,722,245,87,alpha(GOLD,.1+.06*cos(t*2.6)));
        }else if(map==1){
            for(int i=0;i<4;i++){
                int x=485+145*i+(int)(46*sin(t*.47+i));
                glow(g,x,176+(int)(25*cos(t+i)),119,alpha(c(0x6cffe8),.10+.055*sin(t+i)));
            }
        }else{
            glow(g,720,168,124,alpha(c(0xffabda),.16+.08*sin(t*1.2)));
            for(int i=0;i<4;i++){
                int x=(int)((i*421+t*29)%1770)-177;
                fill(g,new GradientPaint(0,311,alpha(c(0xf294dc),0),0,347,alpha(c(0xe7b3ff),.08)),
                        new Ellipse2D.Double(x-180,308+6*i,360,30));
            }
        }
        for(int i=0;i<(map==1?68:38);i++){
            double phase=i*2.399;
            int x=(int)(floorMod(i*347,1440)+36*sin(t*.8+phase));
            int y=map==2?100+i*79%230:70+(int)((i*137+t*(31+i%7*6))%425);
            double a=(.5+.35*sin(phase+t*1.7))*clamp((y-70)/45.)*clamp((495-y)/50.);
            if(map==0&&i%3==0){
                var leaf=(Graphics2D)g.create();
                leaf.translate(x,y);leaf.rotate(t*1.45+phase);leaf.scale(1,.62+.34*cos(t*2+i));
                fill(leaf,alpha(c(0xff8248),a),poly(-11,0,-2,-4,-3,-8,4,-4,9,1,1,6,1,3,-5,4));
                line(leaf,alpha(GOLD,a),1,new Line2D.Double(-9,0,7,1));leaf.dispose();
            }else{
                Color color=map==0?GOLD:map==1?BONE:c(0xffd3ff);
                if(i%4==0)glow(g,x,y,9,alpha(color,a*.52));
                gem(g,x,y,1+i%3,alpha(color,a));
                if(map==2&&i%4==0)fill(g,alpha(BONE,a),poly(x,y-6,x+1,y,x,y+6,x-1,y));
            }
        }
        g.dispose();
    }
    static void aim(Graphics2D g,int x,int y,int mx,int my,boolean on){
        double cx=(x+mx)*.5,cy=min(y,my)-110;
        Color ink=on?c(0xff8b6d):GOLD;
        var arc=new QuadCurve2D.Double(x,y,cx,cy,mx,my);
        line(g,alpha(NIGHT,.9),8,arc);line(g,ink,3,arc);
        for(int i=1;i<11;i++){
            double t=i/11.,s=1-t;
            gem(g,(int)(s*s*x+2*s*t*cx+t*t*mx),(int)(s*s*y+2*s*t*cy+t*t*my),4,BONE);
        }
        if(on){
            var ring=new Ellipse2D.Double(988,462,234,39);
            line(g,alpha(ink,.28),10,ring);line(g,ink,2,ring);
        }
        var q=(Graphics2D)g.create();
        q.translate(mx,my);q.rotate(atan2(my-cy,mx-cx));
        var tip=poly(5,0,-28,-15,-21,0,-28,15);
        line(q,NIGHT,5,tip);fill(q,ink,tip);gem(q,-12,0,4,BONE);q.dispose();
        text(g,on?"松手打出":"拖向敌人 · 松手取消",720,126,UI,20,on?ink:BONE);
    }
    static void energy(Graphics2D canvas,int job,int energy,long clock){
        var g=(Graphics2D)canvas.create();
        g.translate(124,627);
        Color light=LIT[job],base=BASE[job];
        glow(g,0,0,91,alpha(light,.35));
        if(job==0){
            for(int side:new int[]{-1,1}){
                g.scale(side,1);
                var horn=poly(28,-33,47,-48,62,-65,58,-37,43,-12,66,-19,55,5,34,23);
                line(g,NIGHT,5,horn);fill(g,grad(-55,GOLD,65,c(0x814126)),horn);
                fill(g,light,poly(45,-39,59,-58,53,-33,38,-10));g.scale(side,1);
            }
        }else if(job==1){
            for(int i=0;i<12;i++){
                var petal=poly(0,-32,-13,-48,-9,-60,0,-65,9,-60,13,-48);
                line(g,NIGHT,3,petal);fill(g,grad(-65,BONE,26,light),petal);
                fill(g,base,poly(-2,-36,0,-56,2,-36));g.rotate(PI/6);
            }
        }else{
            var q=(Graphics2D)g.create();q.rotate(clock*.00049);
            for(int k=0;k<2;k++){
                line(q,GOLD,1.6f,new Ellipse2D.Double(-70,-32,140,64));
                gem(q,-70,0,7,light);gem(q,70,0,5,BONE);q.rotate(PI/2);
            }
            q.dispose();
        }
        Shape core=job==0?poly(0,-53,45,-27,42,28,0,52,-42,28,-45,-27):new Ellipse2D.Double(-47,-47,94,94);
        line(g,NIGHT,7,core);
        fill(g,new RadialGradientPaint(-9,-30,77,new float[]{0,1},new Color[]{base.brighter(),NIGHT}),core);
        line(g,GOLD,2.4f,core);
        if(job==2)gem(g,0,-47,9,light);
        text(g,""+energy,-9,-5,NUM,48,BONE);text(g,"/3",24,7,NUM,20,GOLD);
        for(int i=-1;i<=1;i++)gem(g,i*18,32-3*i*i,6,i+1<energy?light:c(0x524054));
        text(g,"能量",0,78,UI,17,BONE);
        g.dispose();
    }
    static void end(Graphics2D g,RaidView v,RaidFight f){
        boolean hot=v.paint.hit(RaidView.FIRST+f.hand.size(),1217,596,205,69);
        boolean done=true;
        for(int i=0;i<f.hand.size();i++)if(f.playable(i)){done=false;break;}
        Color tint=BASE[f.job],rim=LIT[f.job];
        double pulse=v.ui.reduced?.6:.5+.5*sin(v.ui.clock*.006);
        Shape flag=cut(1217,596,205,69,29);
        if(done)line(g,alpha(GOLD,.16+.27*pulse),12+(float)(7*pulse),flag);
        fill(g,grad(596,hot?tint.brighter():tint,69,NIGHT),flag);
        line(g,NIGHT,7,flag);line(g,done?GOLD:hot?BONE:rim,2.4f,flag);
        line(g,alpha(GOLD,.65),1.2f,cut(1223,602,193,57,25));
        gem(g,1235,630,6,rim);gem(g,1404,630,6,rim);
        text(g,"结束回合",1319,629,UI,25,hot||done?GOLD:BONE);
        text(g,"空格",1319,683,UI,16,BONE);
    }
}
