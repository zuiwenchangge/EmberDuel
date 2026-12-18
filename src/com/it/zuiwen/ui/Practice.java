package com.it.zuiwen.ui;

import java.util.ArrayList;
import java.awt.event.KeyEvent;
import static com.it.zuiwen.ui.RaidView.*;

/** 在内存中维护练习牌组，绝不借用玩家的远征对象或存档接口。 */
final class Practice {
    static final int JOB=600,STYLE=610,ADD=620,REMOVE=630,PRESET=655,CLEAR=656,START=657,
            TARGET=658,RELIC=659,TARGET_PREV=660,RELIC_PREV=661;
    private static final int[] ENEMIES={8,0,1,2,3,5,6,7,8,9,Duel.BOSS,Duel.QUEEN,Duel.DRAGON};
    final ArrayList<Integer> cards=new ArrayList<>();
    int job,style=2,target,relic=-1;
    int damage,turnDamage,peak,plays;
    String notice="";
    Practice(){preset();}
    String opponent(){return target==0?"试炼石像":Duel.foeName(ENEMIES[target]);}
    String theme(){return style==4?"辅助":Forms.NAMES[job][style];}
    int[] options(){
        if(style==4)return new int[]{0,1,26+job,57+job,30+job};
        int a=Forms.line(job,style);
        return new int[]{a,a+1,a+2,a+3};
    }
    void preset(){
        int line=Forms.line(job,style==4?2:style);
        cards.clear();
        for(int code:new int[]{0,1,1,line,line,line+1,line+1,line+2,line+3,57+job})cards.add(code);
    }
    boolean ended(Raid r){return r.active&&(r.route.fight.hp<=0||r.route.fight.enemyHp<=0);}
    void key(RaidView v,int k){
        if(k==KeyEvent.VK_ESCAPE)v.click(BACK);
        else if(k==KeyEvent.VK_ENTER)v.click(START);
        else if(!v.r.active&&k>=KeyEvent.VK_1&&k<=KeyEvent.VK_5)v.click(STYLE+k-KeyEvent.VK_1);
    }
    void click(RaidView v,int id){
        if(id==BACK){
            if(v.r.active)v.editPractice();
            else v.leavePractice();
            return;
        }
        if(v.r.active){
            if(id==ABANDON||id==START){start(v);return;}
            if(id>=FIRST&&!ended(v.r))play(v,id-FIRST);
            return;
        }
        notice="";
        if(id>=JOB&&id<JOB+3){
            if(job!=id-JOB){job=id-JOB;style=2;preset();v.r.job=job;}
        }else if(id>=STYLE&&id<STYLE+5)style=id-STYLE;
        else if(id>=ADD&&id<ADD+options().length){
            int code=options()[id-ADD];
            if(cards.size()==20)notice="牌组已满，请先移除一张牌";
            else if(RaidCards.grade(code)==4&&cards.contains(code))notice="同名能力只需一张";
            else cards.add(code);
        }else if(id>=REMOVE&&id<REMOVE+cards.size())cards.remove(id-REMOVE);
        else if(id==PRESET&&style!=4)preset();
        else if(id==CLEAR)cards.clear();
        else if(id==TARGET||id==TARGET_PREV)target=Math.floorMod(target+(id==TARGET?1:-1),ENEMIES.length);
        else if(id==RELIC||id==RELIC_PREV)relic=Math.floorMod(relic+1+(id==RELIC?1:-1),9)-1;
        else if(id==START&&cards.size()>=5){start(v);return;}
        v.ui.buttons.clear();v.ui.focus=-1;v.ui.repaint();
    }
    private void start(RaidView v){
        var r=new Raid();r.job=job;r.starter=2+8*job;
        r.rng.setSeed(332);r.depart();r.deck.clear();
        for(int code:cards)r.deck.add(new RaidItem(code,false));
        r.gold=3000;
        if(relic>=0)r.kit.equip(r,RaidKit.relic(relic));
        var m=r.route;m.floor=1;m.title="训练场";
        var f=m.fight=new RaidFight(job,r.hp,ENEMIES[target],1,r.codes(),332,false,false,r.maxHp);
        if(target==0){f.dummy=true;f.enemyHp=f.enemyMax=300;}
        r.kit.prepare(r,f);
        damage=turnDamage=peak=plays=0;
        v.r=r;v.refresh();v.dealOpening();
    }
    private void play(RaidView v,int slot){
        var old=v.r.route.fight;
        boolean end=slot==old.hand.size();
        if(!end&&!old.playable(slot))return;
        if(!v.ui.reduced){
            // 给演出保留独立的出牌前画面，实际战斗沿用原随机序列。
            try{v.motion=new CombatMotion(RaidCodec.decode(RaidCodec.encode(v.r)),slot);}
            catch(java.io.IOException ex){throw new IllegalStateException(ex);}
        }
        int before=old.damageDealt;
        boolean spent=v.r.kit.spent;
        v.r.route.resolveTurn(end?-1:slot);
        int hit=old.damageDealt-before;
        damage+=hit;turnDamage+=hit;peak=Math.max(peak,turnDamage);
        if(end)turnDamage=0;else plays++;
        if(v.motion!=null)v.motion.resolve(old,!spent&&v.r.kit.spent);
        v.ui.sound.play(ended(v.r)?old.hp>0?Sound.Cue.WIN:Sound.Cue.LOSE:Sound.Cue.PLAY);
        v.refresh();
    }
}
