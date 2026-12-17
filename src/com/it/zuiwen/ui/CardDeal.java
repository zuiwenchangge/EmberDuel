package com.it.zuiwen.ui;

import java.awt.*;
import java.awt.image.BufferedImage;
import static com.it.zuiwen.ui.Ink.*;

/** 只读本次抽到的尾部手牌。牌面缓存一次，飞行期间只更新位置、翻面和大小。 */
final class CardDeal {
    record Slot(int x,int y,double angle,int width){}
    static Slot slot(int i,int n){
        double gap=Math.min(176,752./Math.max(1,n-1));
        double offset=(i-(n-1)/2.)*gap;
        return new Slot(720+(int)offset,609+(int)(offset*offset*.00018),offset*.00048,
                i==n-1?200:(int)(gap/1.02));
    }

    static final int PILE_X=73,STAGGER=39;
    final int first,duration;
    final CardRecycle recycle;
    private final int flight,stagger;
    private final BufferedImage[] faces;
    CardDeal(int first,int count,boolean opening){
        this(first,count,opening,null);
    }
    CardDeal(int first,int count,boolean opening,CardRecycle recycle){
        this.recycle=recycle;
        this.first=first;
        flight=opening?375:290;
        stagger=opening?64:STAGGER;
        duration=flight+launch(count-1);
        faces=new BufferedImage[count];
    }
    private int launch(int j){
        if(recycle==null||j<recycle.oldDraw)return j*stagger;
        return recycle.end+32+(j-recycle.oldDraw)*stagger;
    }
    int drawn(int age){
        int n=0;
        while(n<faces.length&&age>=launch(n))n++;
        return n;
    }
    void draw(Graphics2D g,RaidPaint p,RaidFight f,int age){
        for(int j=0;j<faces.length;j++){
            int i=j+first;
            double t=clamp((age-launch(j))/(double)flight);
            if(t<=0)continue;
            var dest=slot(i,f.hand.size());
            if(t>=1){
                RaidBattle.face(g,p,f,i,dest,false);
                continue;
            }
            double u=1-Math.pow(1-t,2.2),arc=Math.sin(t*Math.PI);
            var q=(Graphics2D)g.create();
            q.translate(PILE_X+(dest.x-PILE_X)*u,717+(dest.y-717)*u-91*arc);
            q.rotate(dest.angle*u-.46*(1-u)+.07*arc);
            double zoom=.22+.78*u;
            double flip=Math.cos(Math.PI*clamp((t-.09)/.48));
            q.scale(zoom*Math.max(.025,Math.abs(flip)),zoom);
            if(flip>0){
                var back=cut(-99,0,198,280,18);
                fill(q,grad(0,c(0x943353),280,c(0x331932)),back);
                line(q,GOLD,6,back);
                line(q,alpha(GOLD,.7),3,cut(-87,12,174,256,14));
                icon(q,"crest",0,140,4,GOLD);
            }else{
                if(faces[j]==null){
                    var image=new BufferedImage(232,310,BufferedImage.TYPE_INT_ARGB_PRE);
                    var a=image.createGraphics();
                    a.setRenderingHints(g.getRenderingHints());
                    RaidBattle.face(a,p,f,i,new Slot(116,10,0,dest.width),true);
                    a.dispose();
                    faces[j]=image;
                }
                q.drawImage(faces[j],-116,-10,null);
            }
            q.dispose();
        }
    }
}
