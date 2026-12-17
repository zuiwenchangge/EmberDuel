package com.it.zuiwen.ui;

import javax.swing.SwingUtilities;
import java.util.Arrays;
import static com.it.zuiwen.ui.Preview.*;
import static com.it.zuiwen.ui.RaidView.*;

public class DiscardIT {
    static void clickBack(int width,int id){
        var v=ui.raid;
        frame(width);clickButton(id);
        check(v.deckOpen);
        frame(width);
        click(1285*width/1440,775*width/1440);
        check(!v.deckOpen&&v.battle());
    }
    static CombatMotion begin(int slot)throws Exception{
        var v=ui.raid;
        var next=RaidCodec.decode(RaidCodec.encode(v.r));
        var f=next.route.fight;
        var motion=v.motion=new CombatMotion(v.r,slot);
        if(slot==f.hand.size())f.end();else f.play(slot);
        motion.resolve(f);
        v.r=next;v.refresh();
        return motion;
    }
    static void run()throws Exception{
        ui=example();ui.showScreen(GamePanel.Screen.RAID);
        ui.reduced=false;
        var v=ui.raid;
        v.r=PileIT.encounter();v.refresh();
        var original=RaidCodec.encode(v.r);
        for(int w:new int[]{960,1440,2560})
            for(int id:new int[]{DECK,DRAW_PILE,DISCARD_PILE})clickBack(w,id);
        check(Arrays.equals(original,RaidCodec.encode(v.r)));
        var m=begin(3);
        var resolved=RaidCodec.encode(v.r);
        check(!m.discard.exhausted&&m.changes.enemy()==6);
        ui.tick(315);snap("enemy-hit",1440);
        ui.tick(82);snap("played-discard",1440);
        check(ui.buttons.isEmpty());
        ui.tick(250);check(v.motion==null&&v.fading!=null);
        check(Arrays.equals(resolved,RaidCodec.encode(v.r)));
        ui.tick(300);check(v.fading==null);
        frame(1440);clickButton(DISCARD_PILE);snap("discard-overview",1440);
        check(v.pileCards.get(0)==0);
        clickButton(BACK);check(!v.deckOpen);
        m=begin(v.r.route.fight.hand.size());
        check(m.changes.hero()>0);
        ui.tick(152);snap("turn-discard",1440);
        ui.tick(178);snap("hero-hit",1440);
        ui.tick(550);check(v.motion==null);
        v.r=PileIT.encounter();v.refresh();
        v.r.route.fight.hand.set(0,21);
        m=begin(0);
        check(m.discard.exhausted);
        ui.tick(370);snap("exhaust",960);ui.tick(700);
        v.r=PileIT.encounter();v.refresh();
        v.r.route.fight.shield=40;
        m=begin(5);check(m.changes.hero()==0);
        ui.tick(342);snap("blocked",960);ui.tick(700);
        v.r=MotionIT.battle(0,9);v.r.route.fight.enemyHp=1;v.refresh();
        m=begin(0);check(m.changes.enemy()==1&&m.changes.enemyRevive()>0);
        ui.tick(400);snap("revived",960);
        System.out.println("PASS clickable Back at three sizes, played and unplayed discards, exhaust, HP, shield, revival");
    }
    public static void main(String[] args)throws Exception{
        SwingUtilities.invokeAndWait(()->{try{run();}catch(Exception e){throw new RuntimeException(e);}});
    }
}
