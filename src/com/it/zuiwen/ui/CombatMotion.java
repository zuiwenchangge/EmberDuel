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
    final CardDiscard discard;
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
        discard=new CardDiscard(before,slot);
        int code=turn?-1:before.hand.get(action)%100;
        int hit=turn?before.attack():0;
        dotOnly=turn&&before.enemyHp<=before.poison+(before.burn>0?4:0);
        strike=turn?!dotOnly&&hit>0:RaidCards.kind(code)==RaidCards.Kind.ATTACK;
        heavy=turn?hit>=12: RaidCards.cost(code)>1;
        ranged=turn?before.foe==3||before.foe==9||Duel.isBoss(before.foe):scene.job==2;
        dir=turn?-1:1;
        origin=turn?FOE:HERO;
        target=dotOnly?FOE:strike?1440-origin:origin;
        tint=turn?dotOnly?(before.poison>0?MINT:FIRE):strike?(before.foe==Duel.QUEEN?CYAN:FIRE):CYAN:
                switch(code){
                    case 10,11,12,13,26,27,31,41,42,43,44,57,59 -> MINT;
                    case 33,34,35,36 -> c(0xff484d);
                    case 37,38,39,40,49,50,51,52 -> c(0xffdf67);
                    case 45,46,47,48 -> c(0x83bbff);
                    case 18,19,20,21,32 -> FIRE;
                    case 1,6,8,9,22,23,24,25,28 -> CYAN;
                    default -> scene.job==0?c(0x63ffda):scene.job==1?c(0xffb54f):VIOLET;
                };
    }
    private CardDeal draw;
    BattleNumber changes;
    private RaidFight[] frames;
    private BattleNumber[] hits;
    int extra(){return hits==null?0:(hits.length-1)*Combo.GAP;}
    BattleNumber currentHit(){return age<IMPACT?null:hits[index()];}
    int hitAge(){return age-IMPACT-index()*Combo.GAP;}
    int lastImpact(){return IMPACT+extra();}
    private int index(){return min(extra()/Combo.GAP,max(0,(age-IMPACT)/Combo.GAP));}
    private RaidFight prior(int i){return i==0?before:frames[i-1];}
    private void sequence(boolean feather){
        int count=after.impacts==null?1:after.impacts.size();
        frames=new RaidFight[count];
        hits=new BattleNumber[count];
        for(int i=0;i<count;i++){
            boolean last=i==count-1;
            if(last)frames[i]=after;
            else{
                var part=after.impacts.get(i);
                var f=frames[i]=before.simulation();
                f.hp=part.hp();f.enemyHp=part.enemyHp();
                f.shield=part.shield();f.enemyShield=part.enemyShield();
                if(turn){f.discard.addAll(f.hand);f.hand.clear();}
                else{
                    f.hand.remove(slot);
                    f.energy=after.energy;
                    f.discard=after.discard;f.exhaust=after.exhaust;
                }
            }
            hits[i]=BattleNumber.changes(prior(i),frames[i],last&&feather);
        }
        changes=hits[count-1];
    }
    void resolve(RaidFight result){
        resolve(result,false);
    }
    void resolve(RaidFight result,boolean feather){
        after=result;
        sequence(feather);
        discard.exhausted=after.exhaust.size()>before.exhaust.size();
        // 出牌只从原手牌移除一张，换回合则全部重抽。按数量判定，重复牌也有独立动画。
        int first=turn?0:before.hand.size()-1;
        int count=after.hand.size()-first;
        if(count>0&&!lethal()&&!after.escaped){
            CardRecycle refill=null;
            int old=before.draw.size();
            if(count>old){
                // 换回合时余牌先入堆。触发抽牌的技能牌则在效果结束后才弃掉。
                int stock=after.draw.size()+count-old;
                int wait=turn?discard.lastArrival()-lastImpact():0;
                refill=new CardRecycle(old,stock,wait);
                painted=null;
            }
            draw=new CardDeal(first,count,false,refill);
        }
    }
    CardRecycle recycle(){return draw==null?null:draw.recycle;}
    void drawCards(Graphics2D g,RaidPaint p){
        int elapsed=age-lastImpact();
        discard.draw(g,p,age);
        var refill=recycle();
        if(refill!=null)refill.draw(g,elapsed);
        if(deal()!=null)draw.draw(g,p,visible(),elapsed);
        if(refill!=null){
            int left=refill.oldDraw+refill.arrived(elapsed)-draw.drawn(elapsed);
            int right=before.discard.size()+discard.landed(age)-refill.launched(elapsed);
            RaidBattle.badge(g,CardDeal.PILE_X,left);
            RaidBattle.badge(g,CardDiscard.PILE_X,right);
        }
    }
    CardDeal deal(){return age<lastImpact()?null:draw;}
    RaidFight visible(){return age<IMPACT?before:frames[index()];}
    private boolean lethal(){return after!=null&&(after.hp<=0||after.enemyHp<=0);}
    boolean advance(long dt,Sound sound){
        int last=age;
        age=(int)min(age+dt,after==null?122:lastImpact()+max(DEFEAT,draw==null?0:draw.duration));
        if(after==null)return false;
        if(recycle()!=null){
            int at=lastImpact()+recycle().start;
            if(last<at&&age>=at)sound.play(DEAL);
        }
        for(int i=0;i<hits.length;i++){
            int at=IMPACT+i*Combo.GAP;
            int windup=at-(i==0?123:98);
            if(last<windup&&age>=windup&&strike)sound.play(AIR);
            if(last<at&&age>=at){
                var hit=hits[i];
                sound.play(!strike?(dotOnly?Sound.Cue.FIRE:hit.hero()<0?HEAL:GUARD):
                        turn?(hit.hero()==0?GUARD:HURT):hit.enemy()==0?GUARD:heavy?CRUSH:ranged?Sound.Cue.FIRE:CUT);
            }
        }
        if(lethal()){
            if(last<lastImpact()+481&&age>=lastImpact()+481)sound.play(CRUSH);
            if(age<lastImpact()+DEFEAT)return false;
            sound.play(after.hp<=0?LOSE:WIN);
            return true;
        }
        return age>=extra()+(strike?heavy?710:620:546)&&(draw==null||age>=lastImpact()+draw.duration);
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
        Stage.dissolve(g,center,base,clamp((t-.61)/.39));
    }
    void draw(Graphics2D g,Art art){
        int segment=index();
        var chain=new Combo(age,IMPACT,extra());
        double t=chain.hitTime();
        RaidFight state=visible(),prev=prior(segment);
        BattleNumber hit=hits==null?null:hits[segment];
        double power=sin(PI*clamp(age/546.));
        var world=(Graphics2D)g.create();
        double shock=t<0?0:pow(1-clamp(t/172),2)*(heavy?9:5);
        if(strike||dotOnly)world.translate(shock*sin(.095*t),shock*.5*sin(.069*t));
        hero(world,art,chain,hit);
        var enemy=art.monsters[before.foe];
        boolean dead=t>=0&&state.enemyHp<=0;
        boolean blocked=t>=0&&!turn&&strike&&hit.enemy()==0&&(prev.enemyShield>state.enemyShield||chain.extra()>0);
        boolean hurt=t>=0&&(hit.enemy()>0||dotOnly||dead||blocked);
        boolean counter=turn&&strike;
        if(before.rival==null){
            if(counter&&!dead)enemy.attack(world,FOE,Stage.RAID_FLOOR,enemy.raidSize(),HERO,chain,heavy);
            else if(hurt)enemy.react(world,FOE,Stage.RAID_FLOOR,enemy.raidSize(),chain,heavy,blocked,dead);
            else enemy.draw(world,FOE,Stage.RAID_FLOOR,enemy.raidSize(),t,false,false,false,heavy);
        }
        else{
            var flip=(Graphics2D)world.create();flip.translate(1440,0);flip.scale(-1,1);
            var actor=art.attacks[before.rival.job];
            if(dead||hurt&&!counter)actor.react(flip,HERO,Stage.RAID_FLOOR,Stage.HERO_SIZE,chain,heavy,blocked,dead);
            else if(counter){
                actor.attack(flip,HERO,Stage.RAID_FLOOR,Stage.HERO_SIZE,chain);
                actor.release(flip,HERO,Stage.RAID_FLOOR,Stage.HERO_SIZE,FOE,chain,tint);
            }else actor.idle(flip,HERO,Stage.RAID_FLOOR,Stage.HERO_SIZE);
            flip.dispose();
        }
        if(strike&&!turn)art.attacks[scene.job].release(world,HERO,Stage.RAID_FLOOR,Stage.HERO_SIZE,FOE,chain,tint);
        if(!strike&&!dotOnly&&power>0){
            glow(world,origin,Stage.RAID_FLOOR-132,157,alpha(tint,power*.32));
            for(int ring=0;ring<3;ring++){
                int y=Stage.RAID_FLOOR-7-(int)(power*(24+ring*44));
                line(world,alpha(tint,power*.79),2,new Ellipse2D.Double(origin-123,y-21,246,42));
            }
            for(int j=0;j<14;j++)gem(world,origin+(int)(115*cos(j*2.4+age*.004)),Stage.RAID_FLOOR-7-(age/2+j*41)%260,5,alpha(tint,power));
        }
        if(t>=0){
            if(strike||dotOnly)impact(world,t);
            if(turn&&prev.shield>0&&strike)guard(world,HERO,t);
            if(!turn&&prev.enemyShield>0&&strike)guard(world,FOE,t);
            if(turn&&state.enemyHp<prev.enemyHp&&!dotOnly&&t<225)
                glow(world,FOE,Stage.RAID_FLOOR-132,115,alpha(before.poison>0?MINT:FIRE,.52*(1-t/225)));
        }
        world.dispose();
        if(age>=IMPACT){
            if(segment>0)hits[segment-1].draw(g,age-IMPACT-(segment-1)*Combo.GAP,(segment-1)%2);
            numbers(g,age-IMPACT-segment*Combo.GAP,hit,prev,state,segment);
        }
    }
    private void hero(Graphics2D g,Art art,Combo chain,BattleNumber hit){
        double t=chain.hitTime();
        var actor=art.attacks[scene.job];
        boolean dead=t>=0&&visible().hp<=0;
        if(dead||turn&&strike&&t>=0){
            actor.react(g,HERO,Stage.RAID_FLOOR,Stage.HERO_SIZE,chain,heavy,hit.hero()==0,dead);
        }else if(turn||!chain.linking()&&chain.age()>=620){
            actor.idle(g,HERO,Stage.RAID_FLOOR,Stage.HERO_SIZE);
        }else if(strike){
            actor.attack(g,HERO,Stage.RAID_FLOOR,Stage.HERO_SIZE,chain);
        }else{
            actor.prepare(g,HERO,Stage.RAID_FLOOR,Stage.HERO_SIZE,age);
        }
    }
    private void impact(Graphics2D g,double t){
        if(t>=318)return;
        double u=t/318,k=1-pow(1-u,3);
        var a=(Graphics2D)g.create();
        a.translate(target,Stage.RAID_FLOOR-136);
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
            a.rotate(index()%2==0?.77:-.77);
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
        icon(a,"shield",x+(x==HERO?91:-91),Stage.RAID_FLOOR-136,3.8,CYAN);
        a.dispose();
    }
    private void numbers(Graphics2D g,double t,BattleNumber hit,RaidFight prev,RaidFight state,int i){
        hit.draw(g,t,i%2);
        double u=clamp(t/(lethal()?537.:strike?365.:295.));
        if(u>=1)return;
        var a=(Graphics2D)g.create();
        a.setComposite(AlphaComposite.SrcOver.derive((float)clamp((1-u)*4)));
        int y=188-(int)(61*(1-pow(1-u,2)));
        int loss=hit.enemy(),damage=hit.hero();
        if(damage==0&&turn&&strike)text(a,"格挡",478,y,KAI,35,CYAN);
        if(!turn&&strike&&loss==0&&prev.enemyShield>state.enemyShield)text(a,"格挡",961,y,KAI,35,CYAN);
        if(!turn&&state.shield>prev.shield)text(a,"护盾 +"+(state.shield-prev.shield),482,y+(damage==0?49:0),UI,28,CYAN);
        if(!strike&&!dotOnly&&damage==0&&after.shield<=before.shield)
            text(a,turn?before.intent().split(" · ")[0]:RaidCards.name(before.hand.get(slot)),origin+dir*160,y,KAI,30,tint);
        a.dispose();
    }
}
