package com.it.zuiwen.ui;

import java.awt.*;
import static java.lang.Math.*;
import static com.it.zuiwen.ui.Ink.*;

/** 正数为实际失血，负数为治疗。只保留本次结算的数值，飘字收尾不阻塞下一次操作。 */
record BattleNumber(int hero,int enemy,int heroRevive,int enemyRevive) {
    static final int LIFE=555;

    static BattleNumber changes(RaidFight before,RaidFight after,boolean feather){
        boolean revived=!before.revived()&&after.revived();
        return new BattleNumber(feather?before.hp:before.hp-after.hp,
                revived?before.enemyHp:before.enemyHp-after.enemyHp,
                feather?after.hp:0,revived?after.enemyHp:0);
    }
    void draw(Graphics2D g,double age){draw(g,age,0);}
    void draw(Graphics2D g,double age,int lane){
        pop(g,hero,CombatMotion.HERO+177+lane*116,Stage.RAID_FLOOR-173+lane*34,age/LIFE);
        pop(g,enemy,CombatMotion.FOE-177-lane*116,Stage.RAID_FLOOR-173+lane*34,age/LIFE);
        if(heroRevive>0)pop(g,-heroRevive,CombatMotion.HERO+177+lane*116,376,(age-95)/(LIFE-95));
        if(enemyRevive>0)pop(g,-enemyRevive,CombatMotion.FOE-177-lane*116,376,(age-95)/(LIFE-95));
    }
    static void pop(Graphics2D g,int loss,int x,int y,double t){
        if(loss==0||t<0||t>=1)return;
        boolean heal=loss<0;
        String value=(heal?"+":"−")+abs(loss);
        var f=font(NUM,abs(loss)>=10?65:58);
        var shape=f.createGlyphVector(g.getFontRenderContext(),value).getOutline();
        var bounds=shape.getBounds2D();
        double side=x<720?1:-1;
        double scale=.73+.27*clamp(t*12)+.26*sin(PI*clamp(t*4));
        // 贴近受击者弹出，先快后慢，读数停留后下落淡出。
        double rise=87*(1-pow(1-clamp(t/.56),3))-69*pow(clamp((t-.56)/.44),2);
        var a=(Graphics2D)g.create();
        a.setComposite(AlphaComposite.SrcOver.derive((float)clamp((1-t)/.28)));
        a.translate(x+side*18*t,y-rise);
        a.rotate(side*.12*cos(PI*t)*exp(-3*t));
        a.scale(scale,scale);
        a.translate(-bounds.getCenterX(),-bounds.getCenterY());
        Color outline=c(0x251522);
        line(a,outline,10,shape);
        line(a,heal?c(0x21614e):c(0x852e25),4,shape);
        int top=(int)bounds.getMinY(),h=(int)bounds.getHeight();
        fill(a,grad(top,heal?c(0xe2fff5):c(0xfff4cb),h,
                heal?c(0x56f1a1):t<.16?c(0xff7044):c(0xffac58)),shape);
        a.dispose();
    }
}
