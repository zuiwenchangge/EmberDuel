package com.it.zuiwen.ui;

import java.awt.*;
import java.awt.image.BufferedImage;
import static java.lang.Math.*;
import static com.it.zuiwen.ui.Ink.*;

/** 根据出牌前的手牌位置做演出。即使换回合立刻洗牌，仍能看到每一张余牌的去向。 */
final class CardDiscard {
    static final int PILE_X=1367,PILE_Y=750;
    private static final int PLAYED=265,UNPLAYED=268,RELEASE=CombatMotion.IMPACT+30;
    private static final Color TRAIL=c(0x78f5df);
    private final RaidFight before;
    private final BufferedImage[] faces;
    private final int slot,step;
    boolean exhausted;

    CardDiscard(RaidFight before,int slot){
        this.before=before;
        this.slot=slot;
        faces=new BufferedImage[before.hand.size()];
        step=min(30,156/max(1,faces.length-1));
    }
    int lastArrival(){
        if(slot>=0)return RELEASE+PLAYED;
        return faces.length==0?0:UNPLAYED+(faces.length-1)*step;
    }
    int landed(int age){
        if(slot>=0)return !exhausted&&age>=lastArrival()?1:0;
        return age<UNPLAYED?0:min(faces.length,1+(age-UNPLAYED)/step);
    }
    private BufferedImage face(Graphics2D g,RaidPaint p,int i){
        if(faces[i]==null){
            var image=new BufferedImage(232,310,BufferedImage.TYPE_INT_ARGB_PRE);
            var q=image.createGraphics();
            q.setRenderingHints(g.getRenderingHints());
            RaidCardFace.draw(q,p,before.hand.get(i),116,10,1.02,slot>=0,false,slot>=0?"打出":"弃牌");
            q.dispose();
            faces[i]=image;
        }
        return faces[i];
    }
    private static double smooth(double u){
        u=clamp(u);
        return u*u*(3-2*u);
    }
    void draw(Graphics2D g,RaidPaint p,int age){
        if(slot>=0){
            fly(g,p,slot,age);
        }else{
            for(int i=0;i<faces.length;i++)fly(g,p,i,age-(faces.length-1-i)*step);
        }
    }
    private void fly(Graphics2D g,RaidPaint p,int i,int age){
        boolean played=slot>=0;
        int duration=played?PLAYED:UNPLAYED;
        int elapsed=played?age-RELEASE:age;
        double u=clamp(elapsed/(double)duration);
        if(u>=1){
            if(!exhausted){
                double flash=1-clamp((elapsed-duration)/75.);
                if(flash>0)glow(g,PILE_X,PILE_Y,63,alpha(TRAIL,flash*.53));
            }
            return;
        }
        var s=CardDeal.slot(i,faces.length);
        if(!played&&age<=0){RaidBattle.face(g,p,before,i,s,false);return;}
        double lift=played?smooth(age/220.):0;
        double angle=s.angle()*(1-lift);
        // 手牌的旋转轴在上边缘，飞行阶段改用牌心。
        double x=(s.x()-143*sin(angle))*(1-lift)+720*lift;
        double y=(s.y()+143*cos(angle))*(1-lift)+354*lift;
        double size=1-.30*lift;
        if(exhausted&&u>0){
            for(int k=0;k<24;k++){
                double theta=k*2.4;
                gem(g,(int)(x+cos(theta)*(33+u*95)),(int)(y+sin(theta)*77-u*112),
                        2+k%5,alpha(k%2==0?GOLD:TRAIL,sin(PI*u)));
            }
            size*=1-.64*u;
            y-=u*57;
        }else if(u>0){
            double v=smooth(u),height=played?109:85;
            for(int k=1;k<=12;k++){
                double t=smooth(u-k*.012);
                int px=(int)(x+(PILE_X-x)*t),py=(int)(y+(PILE_Y-y)*t-height*4*t*(1-t));
                glow(g,px,py,17-k,alpha(TRAIL,(13-k)*.026*sin(PI*u)));
            }
            x+=(PILE_X-x)*v;
            y+=(PILE_Y-y)*v-height*4*v*(1-v);
            angle+=(played?1.1:.63)*sin(PI*v)+.15*v;
            size+=(.16-size)*smooth(u*1.32);
        }
        var a=(Graphics2D)g.create();
        a.translate(x,y);a.rotate(angle);a.scale(size,size);
        a.setComposite(AlphaComposite.SrcOver.derive((float)(1-smooth(exhausted?u:(u-.84)/.16))));
        a.drawImage(face(g,p,i),-116,-153,null);
        a.dispose();
    }
}
