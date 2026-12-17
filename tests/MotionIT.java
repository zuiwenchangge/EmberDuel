package com.it.zuiwen.ui;

import java.awt.event.KeyEvent;
import javax.swing.SwingUtilities;
import static com.it.zuiwen.ui.Preview.*;
import static com.it.zuiwen.ui.RaidView.*;

/** 用隔离存档核对动作、击杀、跳过演出及落盘先后。 */
public class MotionIT {
    static Raid battle(int job,int foe){
        var r=new Raid();
        r.rng.setSeed(32+job);
        r.map=r.job=job;r.starter=2+job*8;r.depart();
        var options=new java.util.ArrayList<RaidAction>();
        r.route.actions(options);
        options.stream().filter(a->a.label().contains("战斗")).findFirst().orElseThrow().run().run();
        var f=r.route.fight=new RaidFight(job,r.hp,foe,1,r.codes(),84,false,false);
        f.hand.clear();f.hand.addAll(java.util.List.of(0,1,r.starter,0,r.starter+2));
        f.enemyHp=12;
        return r;
    }
    static void verify()throws Exception{
        var db=RaidStoreIT.testDb();
        SaveTest.login(db,"远征旅人");
        var store=db.saves();var v=ui.raid;
        long ver=0;
        for(int job=0;job<3;job++){
            var r=battle(job,job==2?3:0);
            store.writeRaid(ver++,RaidCodec.encode(r));
            ui.activate(OPEN);awaitForm(ui);
            check(v.battle());
            frame(960);clickButton(FIRST);
            ui.tick(260);
            check(v.motion!=null&&v.motion.age<CombatMotion.IMPACT);
            awaitForm(ui);ver++;
            check(ui.frameDelay(true)==16);
            ui.tick(CombatMotion.IMPACT-1-v.motion.age);
            check(v.motion.visible().enemyHp==12);
            snap("motion-launch-"+job,960);
            ui.tick(1);check(v.motion.visible().enemyHp==6);
            ui.tick(47);snap("motion-hit-"+job,960);
            check(ui.buttons.isEmpty());
            ui.key(KeyEvent.VK_1);ui.key(KeyEvent.VK_SPACE);ui.key(KeyEvent.VK_ESCAPE);
            check(!ui.busy&&store.readRaid().revision()==ver);
            ui.tick(500);check(v.motion==null&&v.battle());
            v.click(FIRST);awaitForm(ui);ver++;
            ui.tick(277);check(v.motion.visible().shield>=5);ui.tick(310);
            ui.key(KeyEvent.VK_SPACE);awaitForm(ui);ver++;
            ui.tick(275);snap("motion-counter-"+job,960);
            var reply=v.motion;
            ui.tick(reply.lastImpact()+reply.deal().duration-reply.age);
            check(v.motion==null);
            v.r.route.fight.hand.set(0,0);v.refresh();
            v.click(FIRST);awaitForm(ui);ver++;
            check(v.motion!=null&&v.spoils());
            check(RaidCodec.decode(store.readRaid().payload()).route.fight==null);
            ui.tick(CombatMotion.IMPACT+400);snap("motion-fall-"+job,960);
            ui.tick(170);snap("motion-embers-"+job,960);
            ui.tick(CombatMotion.DEFEAT-571);check(v.motion!=null);
            ui.tick(1);check(v.motion==null&&v.spoils());
            v.click(BACK);
        }
        var r=battle(0,1);r.route.fight.hp=1;
        store.writeRaid(ver++,RaidCodec.encode(r));
        ui.activate(OPEN);awaitForm(ui);ui.key(KeyEvent.VK_SPACE);awaitForm(ui);ver++;
        ui.tick(710);check(v.motion.visible().hp==0);snap("motion-defeat",960);
        ui.tick(500);check(v.motion==null&&v.selecting());v.click(BACK);
        r=battle(1,0);r.route.fight.poison=15;
        store.writeRaid(ver++,RaidCodec.encode(r));
        ui.activate(OPEN);awaitForm(ui);ui.speed=3;
        ui.key(KeyEvent.VK_SPACE);awaitForm(ui);ver++;ui.tick(105);
        check(v.motion.visible().enemyHp==0);ui.tick(300);
        check(v.motion==null&&v.spoils());v.click(BACK);
        r=battle(2,9);r.route.fight.enemyHp=1;
        store.writeRaid(ver++,RaidCodec.encode(r));
        ui.activate(OPEN);awaitForm(ui);ui.speed=1;v.click(FIRST);awaitForm(ui);ver++;
        ui.tick(700);check(v.battle()&&v.motion==null&&v.r.route.fight.enemyHp>0);
        ui.reduced=true;v.r.route.fight.enemyHp=1;v.refresh();v.click(FIRST+1);awaitForm(ui);ver++;
        check(v.motion==null&&v.spoils()&&store.readRaid().revision()==ver);
        v.click(BACK);ui.reduced=false;
        r=battle(0,0);
        var f=r.route.fight;
        f.enemyHp=4;f.shield=10;f.hand.set(0,8);f.play(0);
        store.writeRaid(ver++,RaidCodec.encode(r));ui.activate(OPEN);awaitForm(ui);
        ui.key(KeyEvent.VK_SPACE);awaitForm(ui);ver++;
        ui.tick(641);check(v.motion.visible().enemyHp==0);
        snap("motion-reflect",960);ui.tick(500);check(v.spoils());v.click(BACK);
        r=battle(1,0);store.writeRaid(ver++,RaidCodec.encode(r));
        ui.activate(OPEN);awaitForm(ui);store.writeRaid(ver++,RaidCodec.encode(r));
        v.click(FIRST);awaitForm(ui);
        check(v.motion==null&&!v.error.isEmpty()&&v.battle()&&v.r.route.fight.enemyHp==12);
        check(store.readRaid().revision()==ver);
        System.out.println("PASS windup, impact, input lock, durable victory, defeat, poison, revival, speed and reduced motion");
    }
    public static void main(String[] args)throws Exception{
        SwingUtilities.invokeAndWait(()->{try{verify();}catch(Exception e){throw new RuntimeException(e);}});
    }
}
