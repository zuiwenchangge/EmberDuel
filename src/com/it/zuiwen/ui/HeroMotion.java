package com.it.zuiwen.ui;

import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;

import static com.it.zuiwen.ui.Ink.*;
import static java.lang.Math.*;

/** 两种战斗共用同一套逐帧动作。以支撑脚或椅背定位，伸手和衣摆不会改变人物中心。 */
final class HeroMotion {
    private record Pose(BufferedImage image,int anchor,int ground) {}
    private final Pose[] frames=new Pose[19];
    private final int job;
    private final int height;
    // 同一时钟驱动角色和飞行物。索引 0–8 为原动作，9–13 为过渡，14–17 为防御和受击。
    private record Key(int time,int pose) {}
    private static final Key[][] ATTACK={
        {new Key(0,0),new Key(31,9),new Key(58,1),new Key(88,2),new Key(117,3),
         new Key(139,10),new Key(157,11),new Key(177,4),new Key(235,12),new Key(281,5),
         new Key(338,6),new Key(399,13),new Key(458,7),new Key(530,8)},
        // 原第 3 帧会左右换手，改为持书侧不变的低身预备动作。
        {new Key(0,0),new Key(29,9),new Key(55,1),new Key(81,10),new Key(106,3),
         new Key(126,11),new Key(148,4),new Key(173,12),new Key(228,5),new Key(304,6),
         new Key(363,13),new Key(425,7),new Key(514,8)},
        {new Key(0,0),new Key(24,9),new Key(47,1),new Key(72,2),new Key(99,10),
         new Key(119,3),new Key(139,11),new Key(158,4),new Key(179,12),new Key(239,5),
         new Key(305,13),new Key(362,6),new Key(420,7),new Key(507,8)}
    };
    private final Key[] attack;
    private final BufferedImage flash;
    private final int launch;

    HeroMotion(int job,BufferedImage sheet,BufferedImage flow,BufferedImage brace){
        this.job=job;
        attack=ATTACK[job];
        launch=attack[job==2?8:7].time;
        if(job==0){
            height=385;
            slice(sheet,0,0,409,new int[]{0,400,820,1254},new int[]{203,602,982},395);
            slice(sheet,3,409,806,new int[]{0,400,850,1254},new int[]{97,443,889},783);
            slice(sheet,6,806,1254,new int[]{0,414,820,1254},new int[]{108,592,1031},1211);
            slice(flow,9,0,407,new int[]{0,418,799,1254},new int[]{185,489,850},393);
            // 伸直时的剑尖越过格线，在剑尖与下一帧的龙尾之间折线分隔。
            frames[12]=new Pose(Art.pose(flow,0,407,480,429,0,407,480,407,480,578,439,578,439,836,0,836),51,400);
            frames[13]=new Pose(Art.pose(flow,439,407,397,429,480,407,836,407,836,836,439,836,439,578,480,578),135,400);
            frames[14]=new Pose(Art.pose(flow,836,407,418,429),134,404);
            slice(flow,15,836,1254,new int[]{0,417,836,1254},new int[]{195,619,1034},1224);
        }else if(job==1){
            height=395;
            slice(sheet,0,0,413,new int[]{0,408,812,1254},new int[]{211,570,976},403);
            slice(sheet,3,413,820,new int[]{0,408,836,1254},new int[]{140,493,914},814);
            slice(sheet,6,820,1254,new int[]{0,408,810,1254},new int[]{142,593,999},1244);
            slice(flow,9,0,418,new int[]{0,418,836,1254},new int[]{190,546,916},416);
            slice(flow,12,418,836,new int[]{0,418,836,1254},new int[]{77,541,996},828);
            slice(flow,15,836,1254,new int[]{0,418,836,1254},new int[]{197,611,1038},1245);
        }else{
            height=405;
            for(int y=0;y<1254;y+=418)
                slice(sheet,3*(y/418),y,y+418,new int[]{0,418,836,1254},new int[]{240,632,1051},y+405);
            slice(flow,9,0,414,new int[]{0,418,836,1254},new int[]{237,630,1048},405);
            slice(flow,12,414,832,new int[]{0,426,836,1254},new int[]{237,630,1048},823);
            slice(flow,15,832,1254,new int[]{0,418,836,1254},new int[]{237,630,1048},1241);
        }
        // 原受击图用在后仰与俯身之间，过渡时仍能看到抬手护脸的动作。
        frames[18]=new Pose(brace,brace.getWidth()/2,brace.getHeight());
        flash=Art.silhouette(frames[15].image);
    }
    private void slice(BufferedImage sheet,int first,int y,int bottom,int[] edges,int[] anchor,int ground){
        for(int i=0;i<3;i++){
            var b=Art.pose(sheet,edges[i],y,edges[i+1]-edges[i],bottom-y);
            frames[first+i]=new Pose(b,anchor[i]-edges[i],ground-y);
        }
    }
    int frame(double age){
        int i=0;
        while(i+1<attack.length&&age>=attack[i+1].time)i++;
        return attack[i].pose;
    }
    private static double ease(double t){
        t=clamp(t);
        return t*t*(3-2*t);
    }
    private void paint(Graphics2D g,int x,int base,int size,int index,double flashAmount){
        Pose p=frames[index];
        double scale=(double)size/(index==18?p.image.getHeight():job==1&&index>=9?409:height);
        int left=x-(int)round(p.anchor*scale),top=base-(int)round(p.ground*scale);
        int w=(int)round(p.image.getWidth()*scale),h=(int)round(p.image.getHeight()*scale);
        double r=size*(job==1?.29:.35);
        fill(g,alpha(Color.BLACK,job==2?.27:.4),new Ellipse2D.Double(x-r,base-14,2*r,23));
        g.drawImage(p.image,left,top,w,h,null);
        if(flashAmount>0&&index==15){
            var a=(Graphics2D)g.create();
            a.setComposite(AlphaComposite.SrcOver.derive((float)flashAmount));
            a.drawImage(flash,left,top,w,h,null);
            a.dispose();
        }
    }
    void idle(Graphics2D g,int x,int base,int size){
        paint(g,x,base,size,job==0?0:8,0);
    }
    void draw(Graphics2D g,int x,int base,int size,double age){
        int index=frame(age);
        paint(g,x,base,size,index,0);
        if(job==2&&index==11){
            // 高举与平推出手之间，星芒沿指尖转过弧线。
            double t=clamp((age-139)/19);
            int px=x+(int)((168-12*t)*size/height),py=base-(int)((350-44*t)*size/height);
            var a=(Graphics2D)g.create();
            a.translate(px,py);
            a.scale(size/315.,size/315.);
            glow(a,0,0,36,c(0xb890ff));
            for(int i=0;i<4;i++){
                fill(a,GOLD,poly(0,0,-6,-6,0,-21,6,-6));
                fill(a,BONE,poly(0,0,-4,-4,0,-17,4,-4));
                a.rotate(PI/2);
            }
            a.dispose();
        }
    }
    // 非攻击牌先收拢手臂，再架起防御。峰值与护盾入账同步。
    void prepare(Graphics2D g,int x,int base,int size,double age){
        double t=age-CombatMotion.IMPACT;
        int pose;
        if(t< -184||t>=213){idle(g,x,base,size);return;}
        if(t< -111||t>=148)pose=job==1?0:9;
        else if(t< -53||t>=80)pose=job==1?18:1;
        else pose=14;
        paint(g,x,base,size,pose,0);
    }
    int reaction(double t,boolean heavy,boolean blocked,boolean dead){
        if(dead)return t<52?15:16;
        if(blocked)return t<102?14:t<174?(job==1?18:1):t<222?(job==1?0:9):-1;
        double k=heavy?t*.84:t;
        if(k<48)return 15;
        if(k<97)return 16;
        if(k<129)return 15;
        if(k<163)return 18;
        if(k<216)return 17;
        if(k<262)return job==0?13:job==1?0:6;
        if(k<303)return job==0?7:job==1?8:7;
        return -1;
    }
    void react(Graphics2D g,int x,int base,int size,double t,boolean heavy,boolean blocked,boolean dead){
        int pose=reaction(t,heavy,blocked,dead);
        if(pose<0){idle(g,x,base,size);return;}
        int recoil=(int)round(size*(job==2?.024:blocked?.021:heavy?.074:.046)*ease(t/88)*
                (dead?1:1-ease((t-96)/(heavy?204:154))));
        if(dead&&t>=104){
            Pose p=frames[16];
            double s=(double)size/(job==1?409:height);
            int w=(int)round(p.image.getWidth()*s),h=(int)round(p.image.getHeight()*s);
            CombatMotion.collapse(g,p.image,x-recoil+w/2-(int)round(p.anchor*s),
                    base+h-(int)round(p.ground*s),w,h,-1,(t-104)/(CombatMotion.DEFEAT-104));
            return;
        }
        paint(g,x-recoil,base,size,pose,.65*(1-ease(t/50)));
    }
    // 从出手帧的剑尖、牌面或星芒起飞，恰好在扣血时到达。拖尾沿同一轨迹采样。
    void release(Graphics2D g,int x,int base,int size,int target,double age,Color tint){
        int start=launch;
        if(age<start||age>=CombatMotion.IMPACT+38)return;
        double u=clamp((age-start)/(CombatMotion.IMPACT-start));
        int dx=switch(job){case 0->395;case 1->298;default->152;};
        int dy=switch(job){case 0->254;case 1->328;default->304;};
        int left=x+dx*size/height,top=base-dy*size/height;
        var a=(Graphics2D)g.create();
        a.setComposite(AlphaComposite.SrcOver.derive((float)clamp(1-(age-CombatMotion.IMPACT)/38)));
        double arc=job==0?0:job==1?32:52;
        int px=left,py=top;
        for(int i=10;i>=0;i--){
            double v=max(0,u-i*.041);
            int nx=(int)round(left+(target-left)*v),ny=(int)round(top+(325-top)*v-arc*sin(PI*v));
            if(i<10)line(a,alpha(tint,.72-.065*i),12-i,new Line2D.Double(px,py,nx,ny));
            px=nx;py=ny;
        }
        a.translate(px,py);
        glow(a,0,0,job==1?54:83,alpha(tint,.75));
        if(job==0){
            a.rotate(.14+.29*u);
            double h=36+76*u;
            for(int i=0;i<2;i++){
                var edge=new Path2D.Double();
                edge.moveTo(-h*.72,-h);
                edge.quadTo(h*.92,0,-h*.72,h);
                edge.quadTo(h*(i==0?.26:.67),0,-h*.72,-h);
                fill(a,i==0?tint:Color.WHITE,edge);
            }
        }else if(job==1){
            a.rotate(-.36+PI*2*u);
            var paper=new RoundRectangle2D.Double(-18,-12,36,24,4,4);
            fill(a,BONE,paper);
            line(a,c(0xae4823),2,paper);
            for(int i=0;i<5;i++){
                line(a,c(0xef762b),3,new Line2D.Double(0,-8,0,8));
                a.rotate(PI/5);
            }
        }else{
            a.rotate(PI*u);
            for(int i=0;i<4;i++){
                fill(a,BONE,poly(0,0,-7,-7,0,-35,7,-7));
                a.rotate(PI/2);
            }
        }
        a.dispose();
    }
}
