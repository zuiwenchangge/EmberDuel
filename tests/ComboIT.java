package com.it.zuiwen.ui;

import java.awt.event.KeyEvent;
import javax.swing.SwingUtilities;
import static com.it.zuiwen.ui.Preview.*;

public class ComboIT {
    static RaidFight setup(int foe){
        var v=ui.raid;
        v.r=MotionIT.battle(1,foe);
        var f=v.r.route.fight;
        f.enemyHp=f.enemyMax;f.hand.set(0,15);f.mark=2;
        f.round=4;
        v.refresh();
        return f;
    }
    static void verify()throws Exception{
        ui=example();ui.reduced=false;ui.showScreen(GamePanel.Screen.RAID);
        var v=ui.raid;
        var f=setup(7);
        check(f.intent().contains("9 ×2")&&f.preview(0).contains("7 + 8"));
        snap("intent",1440);
        var m=DiscardIT.begin(0);
        byte[] saved=RaidCodec.encode(v.r);
        ui.tick(247);check(m.visible()==f);
        ui.tick(1);check(m.visible().enemyHp==48&&m.visible().hand.size()==4);
        ui.tick(55);snap("shadow-first",1440);
        ui.tick(Combo.GAP-56);check(m.visible().enemyHp==48&&m.deal()==null);
        ui.tick(1);check(m.visible().enemyHp==40&&m.visible().energy==3);
        ui.tick(55);snap("shadow-second",1440);
        ui.tick(530);check(v.motion==null&&java.util.Arrays.equals(saved,RaidCodec.encode(v.r)));
        check(RaidCodec.decode(saved).route.fight.impacts==null);
        f=v.r.route.fight;
        int hp=f.hp;
        m=DiscardIT.begin(f.hand.size());
        ui.tick(300);snap("blades-first",1440);
        check(m.visible().hp==hp-9&&m.visible().round==4&&m.deal()==null);
        ui.tick(Combo.GAP);snap("blades-second",1440);
        check(m.visible().hp==hp-18&&m.visible().round==5&&m.deal()!=null);
        ui.tick(m.lastImpact()+m.deal().duration-m.age);check(v.motion==null);
        f=setup(1);f.shield=4;
        check(f.intent().contains("×2")&&f.incoming()==3);
        m=DiscardIT.begin(f.hand.size());
        ui.tick(290);check(m.visible().hp==f.hp&&m.visible().shield==1);
        snap("speed-block",960);
        ui.tick(Combo.GAP);check(m.visible().hp==f.hp-3);
        ui.tick(m.lastImpact()+m.deal().duration-m.age);check(v.motion==null);
        f=setup(7);f.hp=4;
        m=DiscardIT.begin(5);
        check(m.extra()==0&&m.changes.hero()==4);ui.tick(1200);
        f=setup(7);f.enemyHp=6;
        m=DiscardIT.begin(0);check(m.extra()==0&&m.changes.enemy()==6);
        ui.tick(1200);
        f=setup(7);f.relics=1<<5;
        m=DiscardIT.begin(0);check(m.extra()==2*Combo.GAP);
        ui.tick(248);check(m.visible().enemyHp==48);
        ui.tick(Combo.GAP);check(m.visible().enemyHp==40);
        ui.tick(Combo.GAP);check(m.visible().enemyHp==33);
        ui.tick(600);check(v.motion==null);
        f=RivalTest.duel(0,0,0,0);
        check(f.intent().contains("×3"));
        f.end();check(f.impacts.size()==3&&f.impacts.get(1).hp()==88&&f.hp==82);
        f=RivalTest.duel(1,14,15);
        check(f.intent().contains("×3"));
        check(f.rival.hand.size()==2&&f.hp==100);
        f.end();check(f.impacts.size()==3);
        ui.showScreen(GamePanel.Screen.PLAY);
        var d=ui.d=ElementsTest.duel(Loadout.Style.SHADE);
        d.encounter(7);d.special=true;d.enemy.HP=d.enemy.maxHP=300;
        d.effects=new Effects(2,0,0,0,false);
        int total=d.damage(0),bonus=d.shadowFollow(0),threat=d.threat();
        hp=d.hero.HP;
        check(bonus>0);
        ui.key(KeyEvent.VK_1);
        ui.tick(265);check(d.enemy.HP==300-total+bonus);
        ui.tick(Combo.GAP);check(d.enemy.HP==300-total);
        ui.tick(770);check(d.hero.HP==hp-threat/2);
        ui.tick(Combo.GAP);check(d.hero.HP==hp-threat);
        ui.tick(475);check(!ui.acting&&d.round==2);
        d=ui.d=ElementsTest.duel(Loadout.Style.BULWARK);
        d.encounter(1);d.special=true;d.effects=new Effects(0,0,0,24,false);
        hp=d.hero.HP;
        ui.key(KeyEvent.VK_1);ui.tick(1035);
        check(ui.doubleReply&&ui.secondHit==0&&hp==d.hero.HP);
        ui.tick(Combo.GAP+475);check(!ui.acting&&hp==d.hero.HP);
        d.encounter(7);d.special=true;ui.reduced=true;
        hp=d.hero.HP;threat=d.threat();
        ui.key(KeyEvent.VK_1);check(!ui.acting&&d.hero.HP==hp-threat);
        System.out.println("PASS shadow & mirror hits, enemy combos, block, lethal interruption, saves, rival and classic timing");
    }
    public static void main(String[] args)throws Exception{
        SwingUtilities.invokeAndWait(()->{try{verify();}catch(Exception e){throw new RuntimeException(e);}});
    }
}
