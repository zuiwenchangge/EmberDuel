package com.it.zuiwen.ui;

import java.awt.event.*;
import java.util.*;
import javax.swing.SwingUtilities;
import static com.it.zuiwen.ui.Preview.*;
import static com.it.zuiwen.ui.RaidView.*;

public class PileIT {
    static Raid encounter(){
        Raid r=MotionIT.battle(2,3);
        r.kit.chosen=true;
        for(int code:new int[]{28,20,118,21,18,22,1})r.deck.add(new RaidItem(code,false));
        for(int id:new int[]{0,1,3,4,5,7})r.kit.worn.add(RaidKit.relic(id));
        var f=r.route.fight;
        f.hand.set(0,28);
        f.draw.clear();f.draw.addAll(List.of(20,118,0,21,18,18));
        f.discard.addAll(List.of(1,22,1));
        return r;
    }
    static void checkPile(int id,List<Integer> expected,int w)throws Exception{
        var v=ui.raid;
        var before=RaidCodec.encode(v.r);
        frame(w);clickButton(id);
        check(v.deckOpen&&v.deckSource==id&&expected.equals(v.pileCards));
        snap(expected.isEmpty()?"empty":id==DRAW_PILE?"draw":"discard",w);
        if(!expected.isEmpty()){
            clickButton(DECK_CARD);
            check(v.deckIndex==0);
            ui.key(KeyEvent.VK_LEFT);
            check(v.deckIndex==expected.size()-1);
            frame(w);
            ui.key(KeyEvent.VK_ESCAPE);
            check(v.deckOpen&&v.deckIndex==-1);
        }
        frame(w);
        click(1285*w/1440,775*w/1440);
        check(!v.deckOpen&&Arrays.equals(before,RaidCodec.encode(v.r)));
    }
    static void run()throws Exception{
        ui=example();ui.player="远征旅人";ui.showScreen(GamePanel.Screen.RAID);
        var v=ui.raid;v.r=encounter();v.refresh();
        ui.reduced=false;v.dealOpening();
        check(ui.frameDelay(true)==16);
        ui.tick(289);snap("deal",1440);
        ui.tick(501);check(v.opening==null);
        snap("hud",1440);
        ui.dispatchEvent(new MouseEvent(ui,MouseEvent.MOUSE_MOVED,0,0,321,96,0,false));
        snap("hover",1440);
        checkPile(DRAW_PILE,List.of(0,18,18,118,20,21),1440);
        checkPile(DISCARD_PILE,List.of(1,22,1),960);
        v.r.route.fight.discard.clear();
        checkPile(DISCARD_PILE,List.of(),960);
        for(boolean turn:new boolean[]{false,true}){
            var f=v.r.route.fight;
            if(turn)f.draw.clear();
            var motion=v.motion=new CombatMotion(v.r,turn?f.hand.size():0);
            var result=RaidCodec.decode(RaidCodec.encode(v.r)).route.fight;
            if(turn)result.end();else result.play(0);
            motion.resolve(result);
            ui.tick(CombatMotion.IMPACT-1);check(motion.deal()==null);
            ui.tick(175);check(motion.deal()!=null&&motion.deal().first==(turn?0:4));
            snap(turn?"redraw":"bonus",960);
            check(ui.buttons.isEmpty());
            check((motion.recycle()!=null)==turn);
            ui.tick(motion.lastImpact()+motion.deal().duration-motion.age);
            check(v.motion==null);
        }
        ui.reduced=true;v.dealOpening();check(v.opening==null);
        v.homeVault=true;v.step=Step.STORAGE;
        for(int i=20;i>=0;i--)v.r.vault.add(RaidFind.treasure(i/3,i%3));
        v.refresh();snap("collection",1440);
        var vault=new Raid();
        vault.vault.addAll(v.r.vault);v.r=vault;
        v.refresh();snap("vault",1440);
        v.homeVault=false;v.step=Step.HERO;
        var map=new Raid();map.rng.setSeed(86);map.depart();
        map.kit.worn.addAll(encounter().kit.worn);map.kit.chosen=true;v.r=map;
        v.refresh();snap("route-hud",1440);
        System.out.println("PASS pile membership, duplicates, no mutation, detail navigation, opening, extra draw and reshuffle");
    }
    public static void main(String[] args)throws Exception{
        SwingUtilities.invokeAndWait(()->{try{run();}catch(Exception e){throw new RuntimeException(e);}});
    }
}
