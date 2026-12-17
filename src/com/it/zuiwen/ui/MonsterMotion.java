package com.it.zuiwen.ui;

import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import static com.it.zuiwen.ui.Ink.*;
import static java.lang.Math.*;

/** 普通战斗和远征共用的敌方动画。时间以命中为零点，位置以脚底为基准。 */
final class MonsterMotion {
    private final int foe;
    private final BufferedImage[] pose=new BufferedImage[9];
    private final BufferedImage flash;
    private final int release;
    private final boolean agile,solid,floating;
    private final Color color;

    MonsterMotion(int foe,BufferedImage sheet){
        this.foe=foe;
        agile=foe==1||foe==7;
        solid=foe==2||foe==6||foe==8;
        floating=foe==3||foe==4||foe==9||foe==10;
        release=agile?-82:solid?-96:floating||foe==11?-125:-106;
        color=c(switch(foe){
            case 1,5->0xff4f65;
            case 6,7->0x49f7ff;
            case 9->0x80ff64;
            case 10->0x82cbff;
            case 11->0xcd61ff;
            case 2->0xffdb73;
            default->0xff883b;
        });
        // 每行的分隔位置不同，逐行裁切，保留挥击时越过等分线的部分。
        int[] cuts=CUTS[foe];
        for(int i=0;i<9;i++){
            int row=i/3,col=i%3;
            int top=row==0?0:cuts[row-1];
            int bottom=row==2?sheet.getHeight():cuts[row];
            int left=col==0?0:cuts[1+row*2+col];
            int right=col==2?sheet.getWidth():cuts[2+row*2+col];
            if(agile&&(i==3||i==4)){
                // 刀尖伸到上一格的靴子上方，在两者间留出折线。
                int split=foe==1?415:417,step=foe==1?688:723,boot=foe==1?445:428;
                if(i==3)right=boot;else left=split;
                var cropped=i==3?Art.pose(sheet,left,top,right-left,bottom-top,
                        left,top,split,top,split,step,boot,step,boot,bottom,left,bottom):
                        Art.pose(sheet,left,top,right-left,bottom-top,
                        split,top,right,top,right,bottom,boot,bottom,boot,step,split,step);
                pose[i]=trim(cropped,0,0,cropped.getWidth(),cropped.getHeight());
            }else pose[i]=trim(sheet,left,top,right,bottom);
        }
        flash=Art.silhouette(pose[6]);
    }

    private static BufferedImage trim(BufferedImage image,int left,int top,int right,int bottom){
        int x0=right,y0=bottom,x1=left,y1=top;
        int[] row=new int[right-left];
        for(int y=top;y<bottom;y++){
            image.getRGB(left,y,row.length,1,row,0,row.length);
            for(int i=0;i<row.length;i++)if((row[i]>>>24)>96){
                x0=min(x0,left+i);x1=max(x1,left+i);
                y0=min(y0,y);y1=max(y1,y);
            }
        }
        return Art.pose(image,max(left,x0-2),max(top,y0-2),min(right,x1+3)-max(left,x0-2),min(bottom,y1+3)-max(top,y0-2));
    }
    int frame(double t,boolean attack,boolean hit,boolean dead,boolean heavy){
        if(t>=0&&(hit||dead)){
            if(t<54)return 6;
            if(dead||t<(heavy?157:121))return 7;
            if(t<(heavy?252:204))return 8;
            if(t<(heavy?330:285))return 1;
            return 0;
        }
        if(!attack)return 0;
        if(t<-222)return 0;
        if(t<release-65)return 1;
        if(t<release)return 2;
        if(t<(agile?-8:heavy?34:5))return 3;
        if(t<(heavy?125:86))return 4;
        if(t<(heavy?222:178))return 5;
        if(t<(heavy?310:252))return 1;
        return 0;
    }
    private static double smooth(double t){
        t=clamp(t);
        return t*t*(3-2*t);
    }
    void draw(Graphics2D g,int x,int base,int size,double t,boolean attack,boolean hit,boolean dead,boolean heavy){
        int f=frame(t,attack,hit,dead,heavy);
        var b=pose[f];
        // 保留俯身、屈膝造成的高度差，宽度增加时避免把身体缩小。
        double scale=(double)size/pose[0].getHeight();
        scale=min(scale,min(size*1.06/b.getHeight(),490./b.getWidth()));
        int w=(int)round(b.getWidth()*scale),h=(int)round(b.getHeight()*scale);
        double shift=0,lift=0;
        if((hit||dead)&&t>=0){
            double k=smooth(t/78);
            shift=(solid?18:heavy?47:32)*k*(dead?1:1-smooth((t-96)/180));
            lift=(floating?10:solid?0:5)*sin(PI*clamp(t/151));
        }else if(attack){
            double push=smooth((t-release+42)/86)*(1-smooth((t-12)/(agile?151:212)));
            double wind=sin(PI*clamp((t+248)/(248+release)));
            shift=wind*(solid?7:13)-push*(agile?88:solid?42:floating?19:58);
            if(floating)lift=wind*15-6*push;
            if(agile||foe==5)lift=19*sin(PI*clamp((t-release+47)/115));
        }
        int at=x+(int)round(shift*size/300);
        if(dead&&t>=96){
            CombatMotion.collapse(g,b,at,base,w,h,1,(t-96)/(CombatMotion.DEFEAT-96));
            return;
        }
        int foot=base-(int)round(lift*size/300);
        double r=size*.35;
        fill(g,alpha(Color.BLACK,.4),new Ellipse2D.Double(at-r,base-r*.14,2*r,r*.22));
        g.drawImage(b,at-w/2,foot-h,w,h,null);
        if(f==6){
            var a=(Graphics2D)g.create();
            a.setComposite(AlphaComposite.SrcOver.derive((float)(.73*(1-smooth(t/54)))));
            a.drawImage(flash,at-w/2,foot-h,w,h,null);
            a.dispose();
        }
    }

    // 动作轨迹与角色共用出手时刻。命中后只留下余光，避免回程划过玩家。
    void effect(Graphics2D g,int x,int base,int size,int target,double t,boolean heavy){
        if(t<release||t>=135)return;
        double u=clamp(1-t/release);
        var a=(Graphics2D)g.create();
        a.setComposite(AlphaComposite.SrcOver.derive((float)(1-smooth(t/135))));
        int left=x-size*ORIGIN[foe][0]/100,top=base-size*ORIGIN[foe][1]/100;
        int end=base-144;
        double arc=floating?48:16;
        if(foe==Duel.DRAGON){
            for(int i=0;i<28;i++){
                double v=u*i/27.,wave=v*23-t*.052;
                int px=left+(int)((target-left)*v),py=top+(int)((end-top)*v+sin(wave)*15*v-30*sin(PI*v));
                int r=(int)((heavy?24:19)*(1+v*(1.35+.56*sin(wave))));
                glow(a,px,py,r*2,alpha(color,.58));
                glow(a,px,py,r,BONE);
                int tail=(int)(v*45);
                fill(a,alpha(color,.8),poly(px,py,px+tail,py-r,px+tail*2,py-r*2,px+tail,py-r/2));
                gem(a,px,py+(int)(sin(1.7*wave)*r*1.7),2+i%5,BONE);
            }
        }else if(solid){
            // 冲击从盾底向前传播。碎片从各自的落点弹起，随后原地散落。
            double elapsed=t-release;
            for(int i=0;i<22;i++){
                double v=i/21.,life=(elapsed+release*v)/158;
                if(life<0||life>=1)continue;
                int px=left+(int)((target-left)*v),py=base-10+i*13%17;
                int h=(int)((heavy?1.25:1)*(44+i*47%70)*4*life*(1-life));
                int k=px-(int)(life*(12+i%5*9));
                glow(a,px,py,42,alpha(color,.76*(1-life)));
                fill(a,alpha(color,.82*(1-life)),poly(px-16,py,k-16,py-h,k,py-h*2/3,px+7,py));
                fill(a,alpha(BONE,1-life),poly(px-9,py,k-13,py-h,k,py-h/3));
                gem(a,k-13,py-h-6,2+i%6,color);
            }
        }else{
            int px=left,py=top;
            for(int i=11;i>=0;i--){
                double v=max(0,u-.039*i);
                int nx=left+(int)((target-left)*v),ny=top+(int)((end-top)*v-arc*sin(PI*v));
                if(i<11)line(a,alpha(color,.7-.06*i),15-i,new Line2D.Double(px,py,nx,ny));
                px=nx;py=ny;
            }
            a.translate(px,py);
            glow(a,0,0,heavy?85:57,alpha(color,.82));
            if(foe==Duel.QUEEN){
                for(int i=-2;i<=2;i++){
                    int y=i*(int)(19+sin(PI*u)*27);
                    int k=abs(i)*17;
                    fill(a,color,poly(k-55,y,k+28,y-13,k+51,y,k+28,y+13));
                    fill(a,BONE,poly(k-55,y,k+28,y-9,k+39,y));
                }
            }else if(floating){
                for(int i=-1;i<=1;i++){
                    if(i!=0&&!heavy)continue;
                    int dy=(int)(i*104*sin(PI*u));
                    glow(a,0,dy,52,color);
                    glow(a,0,dy,28,BONE);
                    fill(a,BONE,new Ellipse2D.Double(-11,dy-11,22,22));
                }
            }else{
                a.rotate(agile?-.83:.48);
                for(int i=0;i<(agile?2:1);i++){
                    var cut=new Path2D.Double();
                    double h=40+87*u;
                    cut.moveTo(65,-h);
                    cut.quadTo(-88,0,65,h);
                    cut.quadTo(-48,0,65,-h);
                    fill(a,color,cut);
                    a.scale(.8,.87);fill(a,BONE,cut);
                    a.translate(66,0);
                }
            }
        }
        a.dispose();
    }
    private static final int[][] ORIGIN={
        {73,58},{94,63},{63,38},{57,62},{54,70},{76,31},
        {62,36},{98,31},{61,37},{52,54},{53,65},{74,53}
    };
    private static final int[][] CUTS={
        {418, 836, 418, 836, 427, 836, 418, 836},
        {418, 830, 418, 836, 442, 844, 418, 837},
        {418, 836, 418, 836, 436, 836, 418, 836},
        {418, 830, 418, 836, 418, 836, 418, 836},
        {418, 836, 418, 836, 418, 836, 418, 836},
        {418, 836, 418, 836, 437, 836, 418, 836},
        {418, 833, 418, 834, 418, 836, 417, 844},
        {418, 836, 418, 836, 423, 836, 418, 836},
        {418, 836, 418, 836, 420, 836, 418, 836},
        {418, 836, 418, 836, 418, 836, 418, 836},
        {418, 836, 418, 836, 418, 836, 418, 836},
        {418, 836, 418, 836, 418, 836, 418, 836}
    };
}
