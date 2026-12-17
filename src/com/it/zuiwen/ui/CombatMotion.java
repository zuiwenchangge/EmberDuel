package com.it.zuiwen.ui;

import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import static java.lang.Math.*;
import static com.it.zuiwen.ui.Ink.*;
import static com.it.zuiwen.ui.Sound.Cue.*;

/** 只读战斗演出。技能和结算仍只执行一次，慢写入时只播放预备动作。 */
final class CombatMotion {
    static final int IMPACT=248,DEFEAT=880;
    static final int HERO=335,FOE=1105;
    private static final Color CYAN=c(0x78faff),FIRE=c(0xff8152),VIOLET=c(0xc495ff),MINT=c(0x74ffb1);
    final Raid scene;
    final RaidFight before;
    private RaidFight after;
    final int slot;
    private final boolean turn,strike,ranged,dotOnly,heavy;
    private final Color tint;
    private final int dir,target,origin;
    int age;
    BufferedImage backdrop;
    RaidFight painted;

    CombatMotion(Raid scene,int action){
        this.scene=scene;
        before=scene.route.fight;
        turn=action==before.hand.size();
        slot=turn?-1:action;
        int code=turn?-1:before.hand.get(action)%100;
        int hit=turn?before.attack():0;
        dotOnly=turn&&before.enemyHp<=before.poison+(before.burn>0?4:0);
        strike=turn?!dotOnly&&hit>0:switch(code){
            case 1,5,6,8,9,13,17,21,23,25,26,28 -> false;
            default -> true;
        };
        heavy=turn?hit>=12: RaidCards.cost(code)>1;
        ranged=turn?before.foe==3||before.foe==9||Duel.isBoss(before.foe):scene.job==2;
        dir=turn?-1:1;
        origin=turn?FOE:HERO;
        target=dotOnly?FOE:strike?1440-origin:origin;
        tint=turn?dotOnly?(before.poison>0?MINT:FIRE):strike?(before.foe==Duel.QUEEN?CYAN:FIRE):CYAN:
                switch(code){
                    case 10,11,12,13,26,27,31 -> MINT;
                    case 18,19,20,21,32 -> FIRE;
                    case 1,6,8,9,22,23,24,25,28 -> CYAN;
                    default -> scene.job==0?c(0x63ffda):scene.job==1?c(0xffb54f):VIOLET;
                };
    }
    void resolve(RaidFight result){after=result;}
    RaidFight visible(){return age<IMPACT?before:after;}
    private boolean lethal(){return after!=null&&(after.hp<=0||after.enemyHp<=0);}
    boolean advance(long dt,Sound sound){
        int last=age;
        age=(int)min(age+dt,after==null?122:IMPACT+DEFEAT);
        if(last<125&&age>=125&&strike)sound.play(AIR);
        if(last<IMPACT&&age>=IMPACT){
            sound.play(!strike?(dotOnly?Sound.Cue.FIRE:after.hp>before.hp?HEAL:GUARD):
                    turn?(after.hp==before.hp?GUARD:HURT):heavy?CRUSH:ranged?Sound.Cue.FIRE:CUT);
        }
        if(lethal()){
            if(last<IMPACT+481&&age>=IMPACT+481)sound.play(CRUSH);
            if(age<IMPACT+DEFEAT)return false;
            sound.play(after.hp<=0?LOSE:WIN);
            return true;
        }
        return age>=(strike?heavy?710:620:546);
    }
    private static double ease(double t){
        t=clamp(t);
        return t*t*(3-2*t);
    }
    // 以落脚点为支点加速倾倒，触地后短暂回弹，最后才淡出。
    static void collapse(Graphics2D g,BufferedImage sprite,int x,int base,int w,int h,int side,double t){
        if(t>=1)return;
        double landing=clamp(t/.55),bounce=clamp((t-.55)/.19);
        double angle=1.46*landing*landing-.16*sin(PI*bounce);
        double fade=1-ease((t-.67)/.33);
        // 身体倒向外侧时，脚底顺势滑向场内，给横倒的长披风留出空间。
        int slide=(int)(side*(22*ease(t/.21)-134*ease((t-.16)/.39)));
        Graphics2D a=(Graphics2D)g.create();
        a.translate(x+slide,base);
        a.setComposite(AlphaComposite.SrcOver.derive((float)fade));
        fill(a,alpha(Color.BLACK,.5),new Ellipse2D.Double(side*102*landing-139,-11,278,23));
        a.clipRect(-550,-530,1100,540);
        a.translate(0,-min(w*.29,75)*sin(angle)-14*sin(PI*bounce));
        a.rotate(side*angle);
        a.drawImage(sprite,-w/2,-h,w,h,null);
        a.dispose();
        if(t<.53)return;
        double dust=(t-.53)/.47;
        int center=x+side*115;
        for(int i=0;i<52;i++){
            double u=clamp(dust*(1.1+.14*(i%5)));
            int px=center+(i*97%219-109)+(int)((i%2==0?1:-1)*u*(40+i%7*13));
            int py=base-9-(int)((12+i*47%81)*4*u*(1-u));
            gem(g,px,py,2+i%4,alpha(i%3==0?GOLD:FIRE,(1-u)*.84));
        }
        Stage.dissolve(g,center,clamp((t-.61)/.39));
    }
    void playedCard(Graphics2D g,RaidPaint paint){
        if(slot<0||age>=IMPACT)return;
        int n=before.hand.size();
        double offset=(slot-(n-1)/2.)*min(176,752./max(1,n-1));
        double u=ease(age/(double)IMPACT);
        var a=(Graphics2D)g.create();
        a.translate(720+offset*(1-u),609+offset*offset*.00018-227*u);
        a.rotate(offset*.00048*(1-u));
        a.setComposite(AlphaComposite.SrcOver.derive((float)(1-ease((u-.32)/.65))));
        RaidCardFace.draw(a,paint,before.hand.get(slot),0,0,1.02-.68*u,true,false,null);
        a.dispose();
    }
    void draw(Graphics2D g,Art art){
        double t=age-IMPACT;
        double power=sin(PI*clamp(age/546.));
        var world=(Graphics2D)g.create();
        double shock=t<0?0:pow(1-clamp(t/172),2)*(heavy?9:5);
        if(strike||dotOnly)world.translate(shock*sin(.095*t),shock*.5*sin(.069*t));
        hero(world,art,t);
        var enemy=art.monsters[before.foe];
        boolean dead=t>=0&&after.enemyHp<=0;
        boolean hurt=t>=0&&(after.enemyHp<before.enemyHp||dotOnly||dead);
        boolean counter=turn&&strike;
        if(before.rival==null)enemy.draw(world,FOE,472,294,t,counter,hurt,dead,heavy);
        else{
            var flip=(Graphics2D)world.create();flip.translate(1440,0);flip.scale(-1,1);
            var actor=art.attacks[before.rival.job];
            if(dead||hurt&&!counter)actor.react(flip,HERO,472,305,t,heavy,false,dead);
            else if(counter){
                actor.draw(flip,HERO,472,305,age);
                actor.release(flip,HERO,472,305,FOE,age,tint);
            }else actor.idle(flip,HERO,472,305);
            flip.dispose();
        }
        if(strike&&!turn)art.attacks[scene.job].release(world,HERO,472,315,FOE,age,tint);
        if(counter&&before.rival==null)enemy.effect(world,FOE,472,294,HERO,t,heavy);
        if(!strike&&!dotOnly&&power>0){
            glow(world,origin,334,157,alpha(tint,power*.32));
            for(int i=0;i<3;i++){
                int y=465-(int)(power*(24+i*44));
                line(world,alpha(tint,power*.79),2,new Ellipse2D.Double(origin-123,y-21,246,42));
            }
            for(int i=0;i<14;i++)gem(world,origin+(int)(115*cos(i*2.4+age*.004)),465-(age/2+i*41)%260,5,alpha(tint,power));
        }
        if(t>=0){
            if(strike||dotOnly)impact(world,t);
            if(turn&&before.shield>0&&strike)guard(world,HERO,t);
            if(!turn&&before.enemyShield>0&&strike)guard(world,FOE,t);
            if(turn&&after.enemyHp<before.enemyHp&&!dotOnly&&t<225)
                glow(world,FOE,340,115,alpha(before.poison>0?MINT:FIRE,.52*(1-t/225)));
        }
        world.dispose();
        if(t>=0)numbers(g,t);
    }
    private void hero(Graphics2D g,Art art,double t){
        var actor=art.attacks[scene.job];
        boolean dead=t>=0&&after.hp<=0;
        if(dead||turn&&strike&&t>=0){
            actor.react(g,HERO,472,315,t,heavy,after.hp==before.hp,dead);
        }else if(turn||age>=620){
            actor.idle(g,HERO,472,315);
        }else if(strike){
            actor.draw(g,HERO,472,315,age);
        }else{
            actor.prepare(g,HERO,472,315,age);
        }
    }
    private void impact(Graphics2D g,double t){
        if(t>=318)return;
        double u=t/318,k=1-pow(1-u,3);
        var a=(Graphics2D)g.create();
        a.translate(target,332);
        a.setComposite(AlphaComposite.SrcOver.derive((float)(1-u)));
        glow(a,0,0,heavy?186:145,alpha(tint,.79));
        double radius=25+k*(heavy?145:109);
        line(a,alpha(BONE,.78),1+(float)(6*(1-k)),new Ellipse2D.Double(-radius,-radius,radius*2,radius*2));
        for(int i=0;i<24;i++){
            double ang=2.4*i+.32;
            int len=(int)(k*(61+i*67%138)),d=(int)((1-u)*(21+i%7*5));
            a.rotate(ang);
            fill(a,i%3==0?tint:BONE,poly(len-d,0,len,3,len+d,0,len,-2));
            a.rotate(-ang);
        }
        if(!ranged&&!dotOnly){
            a.scale(dir,1);
            a.rotate(.77);
            int length=(int)(130+127*k);
            fill(a,tint,poly(-length,4,0,-23,length,-4,0,23));
            fill(a,Color.WHITE,poly(-length,4,0,-7,length,-4,0,7));
        }
        a.dispose();
    }
    private void guard(Graphics2D g,int x,double t){
        if(t>=255)return;
        var a=(Graphics2D)g.create();
        a.setComposite(AlphaComposite.SrcOver.derive((float)(1-t/255)));
        icon(a,"shield",x+(x==HERO?91:-91),338,3.8,CYAN);
        a.dispose();
    }
    private void numbers(Graphics2D g,double t){
        double u=clamp(t/(lethal()?537.:strike?365.:295.));
        if(u>=1)return;
        var a=(Graphics2D)g.create();
        a.setComposite(AlphaComposite.SrcOver.derive((float)clamp((1-u)*4)));
        int y=188-(int)(61*(1-pow(1-u,2))),size=(int)(46+13*sin(PI*clamp(u*4)));
        int loss=before.enemyHp-after.enemyHp,damage=before.hp-after.hp;
        if(loss!=0)text(a,(loss<0?"+":"−")+abs(loss),906,y,NUM,size,loss<0?MINT:GOLD);
        if(damage!=0)text(a,(damage<0?"+":"−")+abs(damage),534,y,NUM,size,damage<0?MINT:FIRE);
        if(damage==0&&turn&&strike)text(a,"格挡",478,y,KAI,35,CYAN);
        if(!turn&&strike&&loss==0&&before.enemyShield>after.enemyShield)text(a,"格挡",961,y,KAI,35,CYAN);
        if(!turn&&after.shield>before.shield)text(a,"护盾 +"+(after.shield-before.shield),482,y+49,UI,28,CYAN);
        if(!strike&&!dotOnly&&damage==0&&after.shield<=before.shield)
            text(a,turn?before.intent().split(" · ")[0]:RaidCards.name(before.hand.get(slot)),origin+dir*160,y,KAI,30,tint);
        a.dispose();
    }
}
