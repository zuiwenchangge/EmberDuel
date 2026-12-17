package com.it.zuiwen.ui;

import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;

import static com.it.zuiwen.ui.Ink.*;
import static java.lang.Math.*;

/** 两种战斗共用同一套逐帧动作。以支撑脚或椅背定位，伸手和衣摆不会改变人物中心。 */
final class HeroMotion {
    private record Pose(BufferedImage image,int anchor,int ground) {}
    private final Stage.Footprint[] feet=new Stage.Footprint[19];
    private final int hover;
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
    // 两种落点交替衔接。DRIVE 从正手接反手，RETURN 从反手接正手。
    // 只使用发力中的姿势，手脚还没合拢就进入下一次出手。
    private static final Key[][] DRIVE={
        {new Key(0,12),new Key(54,5),new Key(148,6),new Key(222,3),
         new Key(288,10),new Key(346,11),new Key(388,4)},
        {new Key(0,5),new Key(87,13),new Key(158,6),new Key(246,3),
         new Key(306,11),new Key(348,4),new Key(390,12)},
        {new Key(0,5),new Key(78,12),new Key(154,4),new Key(227,11),
         new Key(286,3),new Key(361,11)}
    };
    private static final Key[][] RETURN={
        {new Key(0,4),new Key(63,11),new Key(131,10),new Key(213,3),
         new Key(284,10),new Key(337,11),new Key(378,4),new Key(416,12)},
        {new Key(0,12),new Key(58,5),new Key(129,13),new Key(202,10),
         new Key(264,3),new Key(312,11),new Key(343,4),new Key(373,12),new Key(421,5)},
        {new Key(0,11),new Key(65,3),new Key(145,10),new Key(226,3),
         new Key(293,11),new Key(349,4),new Key(392,12),new Key(425,5)}
    };
    private final Key[] attack;
    private final BufferedImage flash;
    private final int launch;

    HeroMotion(int job,BufferedImage sheet,BufferedImage flow,BufferedImage brace){
        this.job=job;
        hover=job==2?14:0;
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
        for(int i=0;i<frames.length;i++){
            Pose p=frames[i];
            feet[i]=job==2?new Stage.Footprint(p.ground,p.anchor,p.anchor)
                    :Stage.Footprint.measure(p.image,p.anchor,p.ground);
        }
        flash=Art.silhouette(frames[15].image);
    }
    private void slice(BufferedImage sheet,int first,int y,int bottom,int[] edges,int[] anchor,int ground){
        for(int i=0;i<3;i++){
            var b=Art.pose(sheet,edges[i],y,edges[i+1]-edges[i],bottom-y);
            frames[first+i]=new Pose(b,anchor[i]-edges[i],ground-y);
        }
    }
    int frame(double age){
        return sample(attack,age);
    }
    private static int sample(Key[] keys,double t){
        int i=0;
        while(i+1<keys.length&&t>=keys[i+1].time)i++;
        return keys[i].pose;
    }
    int attackFrame(Combo chain){
        if(chain.linking())return sample((chain.reverse()?RETURN:DRIVE)[job],chain.hitTime());
        // 反手的终点比原动作略早，先过伸展帧，再接入原本的收招。
        if(chain.reverse()){
            double t=chain.hitTime();
            if(t<40)return DRIVE[job][DRIVE[job].length-1].pose;
            if(job==2&&t<70)return 12;
            return frame(CombatMotion.IMPACT+(t-40)*1.14);
        }
        return frame(chain.age());
    }
    private int stride(Combo chain,int index,int size){
        if(job==2||chain.extra()==0||chain.since()<0)return 0;
        // 压低重心时将支点从后脚换到前脚，抵消不同帧的脚距变化。
        int extension=job==0?switch(index){
            case 6->50;case 3->42;case 10->24;case 5->10;default->0;
        }:switch(index){
            case 13->64;case 6->74;case 3->60;case 10->57;case 11->30;default->0;
        };
        double plant=ease(chain.since()/154)*(1-ease((chain.since()-chain.extra())/246));
        return (int)round(plant*(36+extension)*size/height);
    }

    void attack(Graphics2D g,int x,int base,int size,Combo chain){
        if(chain.since()<0||chain.extra()==0){
            draw(g,x,base,size,chain.age());
            return;
        }
        int pose=attackFrame(chain);
        int at=x+stride(chain,pose,size);
        paint(g,at,base,size,pose,0);
        if(!chain.linking())return;
        double t=chain.hitTime();
        // 追击前的光点始终贴在剑尖、掌心或星芒上，随后由 release 接走。
        double light=ease((t-85)/130)*(1-ease((t-320)/50));
        if(light==0)return;
        int dx,dy;
        if(job==0){
            dx=switch(pose){case 6->274;case 3->286;case 10->275;case 11->370;default->332;};
            dy=switch(pose){case 6->250;case 3->247;case 10->310;case 11->258;default->195;};
        }else if(job==1){
            dx=switch(pose){case 6->181;case 13->161;case 3->194;case 10->168;default->270;};
            dy=switch(pose){case 6->316;case 13->290;case 3->312;case 10->296;default->317;};
            if(pose==3||pose==10||pose==11||pose==4)light*=.36;
        }else{
            dx=switch(pose){case 3->92;case 10->73;case 11->158;default->166;};
            dy=switch(pose){case 3->390;case 10->320;case 11->362;default->314;};
        }
        var a=(Graphics2D)g.create();
        a.translate(at+dx*size/height,base-dy*size/height-hover);
        a.setComposite(AlphaComposite.SrcOver.derive((float)light));
        a.rotate(t*.008);
        glow(a,0,0,39,alpha(job==0?c(0x63ffda):job==1?GOLD:c(0xc889ff),.8));
        for(int j=0;j<4;j++){
            fill(a,BONE,poly(0,0,-3,-3,0,j%2==0?-18:-10,3,-3));
            a.rotate(PI/2);
        }
        a.dispose();
    }
    private static double ease(double t){
        t=clamp(t);
        return t*t*(3-2*t);
    }
    private void paint(Graphics2D g,int x,int base,int size,int index,double flashAmount){
        paint(g,x,base,size,index,flashAmount,0);
    }
    private void paint(Graphics2D g,int x,int base,int size,int index,double flashAmount,int bob){
        Pose p=frames[index];
        double scale=(double)size/(index==18?p.image.getHeight():job==1&&index>=9?409:height);
        int left=x-(int)round(p.anchor*scale),top=base-hover+bob-(int)round(feet[index].sole()*scale);
        int w=(int)round(p.image.getWidth()*scale),h=(int)round(p.image.getHeight()*scale);
        feet[index].draw(g,left,base,scale,size*(job==1?.26:.34),job==2);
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
    void idle(Graphics2D g,int x,int base,int size,double time){
        if(job==2)paint(g,x,base,size,8,0,(int)round(4*sin(time/520)));
        else idle(g,x,base,size);
    }
    // 在 269 像素的远征站姿上绘制独立发梢和眼睑。脚底和武器锚点保持不动。
    void raidIdle(Graphics2D g,int x,long time){
        int base=Stage.RAID_FLOOR,size=Stage.HERO_SIZE;
        if(time==0){idle(g,x,base,size);return;}
        double wind=sin(time*.0023)+.36*sin(time*.004);
        double breath=sin(time*.0018);
        int bob=job==2?(int)round(4*sin(time/520.)):0;
        var a=(Graphics2D)g.create();
        a.translate(x-335,base-497+bob);
        var lock=new Path2D.Double();
        var hem=new Path2D.Double();
        Color hair;
        if(job==0){
            hair=c(0xe5cddd);
            lock.moveTo(340,281);lock.curveTo(309,312,257,280+wind*5,254,324+wind*9);
            lock.curveTo(269,288+wind*4,304,323,340,293);
            hem.moveTo(340,328);hem.quadTo(282,383,273+wind*3,443);
            hem.quadTo(298,429,332,373);
        }else if(job==1){
            hair=c(0xf46c37);
            lock.moveTo(338,260);lock.curveTo(330,316,236+wind*5,330,267+wind*7,365+wind*5);
            lock.curveTo(249+wind*5,333,333,307,338,272);
            hem.moveTo(345,347);hem.quadTo(323,411,289+wind*4,447);
            hem.lineTo(329,437);
        }else{
            hair=c(0x8551ab);
            lock.moveTo(309,284);lock.curveTo(266,293,237,318+wind*7,221,296+wind*9);
            lock.curveTo(236,325+wind*7,280,299,310,290);
            hem.moveTo(335,359);hem.quadTo(316,401,308+wind*3,430);
            hem.lineTo(331,409);
        }
        fill(a,hair,lock);fill(a,job==1?c(0x382430):c(0x64416f),hem);
        paint(g,x,base,size,job==0?0:8,0,bob);
        // 衣领随呼吸起伏，细节始终局限在领口和肩带处。
        var fold=new QuadCurve2D.Double();
        if(job==0)fold.setCurve(338,313,344,324+breath*2,348,334);
        if(job==1)fold.setCurve(351,281,353,289+breath*2,361,297);
        if(job==2)fold.setCurve(331,296,336,303+breath*2,342,305);
        line(a,alpha(BONE,.42),1.5f,fold);
        double closed=clamp((90-abs(time%(3940+job*303)-2970))/47.);
        if(closed>0){
            if(job==0){lid(a,361.5,285.4,4.7,closed);lid(a,372,286,2,closed);}
            if(job==1){lid(a,352,254.5,4.8,closed);lid(a,363,255,2,closed);}
            if(job==2){lid(a,326,278,4.7,closed);lid(a,336.5,279,2.2,closed);}
        }
        a.dispose();
    }
    private void lid(Graphics2D g,double x,double y,double w,double closed){
        double top=y-3.2,bottom=top+closed*5.8;
        fill(g,job==2?c(0xe8bacc):c(0xffd6c7),new Ellipse2D.Double(x-w,top,w*2,closed*6.4));
        line(g,c(0x5c3348),1.25f,new QuadCurve2D.Double(x-w,bottom-1,x,bottom+closed,x+w,bottom-1));
    }
    void draw(Graphics2D g,int x,int base,int size,double age){
        int index=frame(age);
        paint(g,x,base,size,index,0);
        if(job==2&&index==11){
            // 高举与平推出手之间，星芒沿指尖转过弧线。
            double t=clamp((age-139)/19);
            int px=x+(int)((168-12*t)*size/height),py=base-hover-(int)((350-44*t)*size/height);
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
    int reaction(Combo chain,boolean heavy,boolean blocked,boolean dead){
        double t=chain.hitTime();
        if(dead||chain.extra()==0)return reaction(t,heavy,blocked,dead);
        if(!chain.linking()){
            int f=reaction(t,heavy,blocked,false);
            return f==18?14:f;
        }
        // 连击中用分腿架防的姿势过渡；旧的 18 号帧会提前并脚站直。
        if(blocked)return t<124||t>=280?14:17;
        double k=heavy?t*.86:t;
        if(k<49)return 15;
        if(k<(chain.reverse()?150:120))return 16;
        if(k<184)return 15;
        if(k<248)return 14;
        return 17;
    }
    void react(Graphics2D g,int x,int base,int size,double t,boolean heavy,boolean blocked,boolean dead){
        react(g,x,base,size,Combo.single(t),heavy,blocked,dead);
    }
    void react(Graphics2D g,int x,int base,int size,Combo chain,boolean heavy,boolean blocked,boolean dead){
        double t=chain.hitTime();
        int pose=reaction(chain,heavy,blocked,dead);
        if(pose<0){idle(g,x,base,size);return;}
        double shift=chain.extra()>0?(job==2?.031:heavy?.074:.052)*chain.recoil(blocked,heavy,dead)
                :(job==2?.024:blocked?.021:heavy?.074:.046)*ease(t/88)*(dead?1:1-ease((t-96)/(heavy?204:154)));
        int recoil=(int)round(size*shift);
        if(dead&&t>=104){
            Pose p=frames[16];
            double s=(double)size/(job==1?409:height);
            int w=(int)round(p.image.getWidth()*s),h=(int)round(p.image.getHeight()*s);
            CombatMotion.collapse(g,p.image,x-recoil+w/2-(int)round(p.anchor*s),
                    base+h-(int)round(feet[pose].sole()*s)-hover,w,h,-1,(t-104)/(CombatMotion.DEFEAT-104));
            return;
        }
        paint(g,x-recoil,base,size,pose,.65*(1-ease(t/50)));
    }
    // 从出手帧的剑尖、牌面或星芒起飞，恰好在扣血时到达。拖尾沿同一轨迹采样。
    void release(Graphics2D g,int x,int base,int size,int target,Combo chain,Color tint){
        double age=chain.flightAge();
        boolean follow=chain.flightIndex()>0;
        boolean rising=chain.flightIndex()%2==1;
        int start=follow?CombatMotion.IMPACT-92:launch;
        if(age<start||age>=CombatMotion.IMPACT+38)return;
        double u=clamp((age-start)/(CombatMotion.IMPACT-start));
        int dx=switch(job){case 0->395;case 1->298;default->152;};
        int dy=switch(job){case 0->254;case 1->328;default->304;};
        if(follow){
            if(job!=2)x+=36*size/height;
            if(job==0){dx=373;dy=rising?256:270;}
            if(job==2&&rising){dx=142;dy=366;}
        }
        int left=x+dx*size/height,top=base-dy*size/height-hover;
        var a=(Graphics2D)g.create();
        a.setComposite(AlphaComposite.SrcOver.derive((float)clamp(1-(age-CombatMotion.IMPACT)/38)));
        double arc=rising?(job==2?68:-59):job==0?0:job==1?32:52;
        int px=left,py=top;
        for(int i=10;i>=0;i--){
            double v=max(0,u-i*.041);
            int nx=(int)round(left+(target-left)*v),ny=(int)round(top+(base-136-top)*v-arc*sin(PI*v));
            if(i<10)line(a,alpha(tint,.72-.065*i),12-i,new Line2D.Double(px,py,nx,ny));
            px=nx;py=ny;
        }
        a.translate(px,py);
        glow(a,0,0,job==1?54:83,alpha(tint,.75));
        if(job==0){
            a.rotate(rising?-.25-.43*u:.14+.29*u);
            double h=36+76*u;
            for(int i=0;i<2;i++){
                var edge=new Path2D.Double();
                edge.moveTo(-h*.72,-h);
                edge.quadTo(h*.92,0,-h*.72,h);
                edge.quadTo(h*(i==0?.26:.67),0,-h*.72,-h);
                fill(a,i==0?tint:Color.WHITE,edge);
            }
        }else if(job==1){
            a.rotate((rising?-1:1)*(-.36+PI*2*u));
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
