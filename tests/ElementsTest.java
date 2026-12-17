package com.it.zuiwen.ui;

import com.it.zuiwen.domain.Consumable;
import java.awt.event.KeyEvent;
import java.nio.file.*;
import java.util.*;
import javax.swing.SwingUtilities;
import static com.it.zuiwen.ui.Loadout.*;
import static com.it.zuiwen.ui.Loadout.Style.*;
import static com.it.zuiwen.ui.Preview.*;
import static com.it.zuiwen.ui.SaveTest.copy;
import static com.it.zuiwen.ui.GamePanel.Screen.*;

public class ElementsTest {
    static Tower setup(Style style){
        var t=new Tower("落日旅人",new int[]{10,6,4},new Random(0),style.job);
        t.attune(style);t.enter(0);
        return t;
    }
    static Duel duel(Style style){
        Duel d=setup(style).duel;
        d.enemy.maxHP=d.enemy.HP=900;d.special=false;
        return d;
    }
    static void turn(Duel d,int card){
        int old=d.enemy.HP,hit=card<2?d.damage(card):0,dot=d.tickPreview(card),counter=d.counterPreview(card);
        if(card==3)d.useFood(0);else d.play(card);
        check(d.enemy.HP==Math.max(0,old-hit-dot));
        if(d.enemy.isAlive())check(d.counter()==counter);
        d.advance();
    }
    static void rules()throws Exception{
        var old=SaveGame.restore("旧塔",Files.readAllBytes(Path.of("build/legacy21.sav")));
        check(copy(old).duel.kit.style()==BASE&&old.duel.gold==9&&old.duel.sold==1&&old.duel.elite());
        for(Style s:Style.values()){
            if(s==BASE)continue;
            Tower t=setup(s);var d=t.duel;
            check(s.strike==d.kit.selected(1)&&s.restore==d.kit.selected(2));
            TowerTest.blocked(()->t.attune(BASE));
            turn(d,1);Tower restored=copy(t);
            check(restored.duel.kit.style()==s&&d.status().equals(restored.duel.status()));
            turn(d,2);turn(restored.duel,2);
            check(Arrays.equals(SaveGame.capture(t).payload(),SaveGame.capture(restored).payload()));
            d.enemy.HP=1;turn(d,0);d.advance();check(d.gold==24&&d.wins==1&&d.status().isEmpty());
            t.proceed();t.enter(0);t.decide(0);t.fight();
            check(d.kit.style()==s&&d.effects.equals(Effects.NONE));
        }
        var t=SaveTest.sample("旧塔",5);
        t.attune(BLAZE);t=copy(t);t.attune(BASE);
        check(t.duel.kit.selected(1)==Skill.COMET&&t.duel.kit.selected(2)==Skill.FLUX);
        try{t.attune(SHADE);throw new AssertionError();}catch(IllegalArgumentException expected){}
        var d=duel(SUNDER);int base=d.damage(0);turn(d,1);
        check(d.damage(0)==base*13/10);turn(d,2);
        check(d.effects.rounds()==1&&d.effects.vigor()==2);turn(d,0);check(d.damage(0)==base+8);turn(d,0);check(d.damage(0)==base);
        d=duel(BULWARK);int hp=d.hero.HP;
        check(d.counterPreview(1)==0);turn(d,1);
        check(d.hero.HP==hp-10&&!d.enemy.defending&&d.effects.vigor()==1&&d.effects.shield()==0);
        d.encounter(2);d.special=true;turn(d,2);check(d.enemy.defending&&d.effects.vigor()==0);
        d=duel(TOXIN);turn(d,1);turn(d,2);turn(d,1);turn(d,1);
        check(d.effects.layers()==3&&d.effects.rounds()==2);
        d.hero.packageList.add(new Consumable("桃子",10));d.enemy.defending=true;
        turn(d,3);check(!d.enemy.defending&&d.effects.rounds()==1);turn(d,0);check(d.effects.equals(Effects.NONE));
        d=duel(SHADE);base=d.damage(0);turn(d,2);
        check(d.damage(0)==base+d.attack()*80/100);turn(d,0);check(d.damage(0)==base);
        d=duel(BLAZE);turn(d,2);check(d.refund(0)==6&&d.tickPreview(0)==12);
        d.enemy.HP=9;turn(d,2);check(d.wins==1&&!d.enemy.isAlive());
        d=duel(BLAZE);d.encounter(9);d.enemy.HP=6;d.play(2);check(d.revived&&d.enemy.HP==d.enemy.maxHP/3);
        d.counter();d.advance();d.enemy.HP=5;turn(d,2);check(d.gold==60&&d.wins==1);
        d=duel(RIME);d.encounter(2);d.special=false;turn(d,1);d.special=true;turn(d,2);
        check(!d.enemy.defending&&d.effects.equals(Effects.NONE));d.encounter(Duel.BOSS);
        turn(d,1);check(d.round==2&&d.counterPreview(2)==(30-d.defense())*4/10);turn(d,2);
        check(d.round==3&&!d.enemy.defending);
        System.out.println("PASS six paths, 12 skills, damage, revival, timing, legacy 2.1, resume and boss");
    }
    static void screens()throws Exception{
        ui=example(0);ui.player="落日旅人";
        for(Job job:Job.values()){
            ui.tower=new Tower(ui.player,new int[]{10,6,4},new Random(0),job);
            ui.d=ui.tower.duel;ui.showScreen(ROUTE);ui.reduced=false;
            snap("awakening-map",960);
            clickButton(92);check(ui.screen==STYLES);frame(960);
            ui.key(KeyEvent.VK_RIGHT);ui.tick(300);check(ui.focus==93);
            ui.key(KeyEvent.VK_ENTER);check(ui.d.kit.style()==Style.of(job,0));
            snap("styles-"+job,job==Job.MAGE?1440:960);
            ui.key(KeyEvent.VK_3);check(ui.d.kit.style()==BASE);
            ui.key(KeyEvent.VK_2);check(ui.d.kit.style()==Style.of(job,1));
            snap("styles-alt-"+job,960);
            ui.key(KeyEvent.VK_ESCAPE);check(ui.screen==ROUTE);
            ui.key(KeyEvent.VK_C);frame(960);check(ui.buttons.containsKey(92));
            ui.key(KeyEvent.VK_V);check(ui.screen==STYLES);
            ui.key(KeyEvent.VK_ESCAPE);ui.key(KeyEvent.VK_ESCAPE);check(ui.screen==ROUTE);
            ui.key(KeyEvent.VK_1);ui.tick(1200);check(ui.screen==PLAY);
            ui.key(KeyEvent.VK_V);check(ui.screen==PLAY);
            check(ui.d.kit.style()==Style.of(job,1));
            snap("locked-"+job,960);check(!ui.buttons.containsKey(92));
            ui.key(KeyEvent.VK_2);ui.tick(293);snap("impact-"+job,960);ui.tick(1400);
            ui.focus=2;ui.tick(300);snap("status-"+job,960);
            ui.key(KeyEvent.VK_3);ui.tick(1120);snap("response-"+job,960);ui.tick(450);
            check(!ui.acting&&ui.d.round==3);
        }
        ui.tower=setup(TOXIN);ui.d=ui.tower.duel;ui.showScreen(PLAY);ui.speed=3;
        ui.key(KeyEvent.VK_2);ui.tick(520);ui.focus=1;ui.tick(300);
        snap("poison",1440);
        ui.reduced=true;ui.key(KeyEvent.VK_3);check(!ui.acting&&ui.d.effects.layers()==2);
        snap("poison-small",960);
        ui.d.enemy.HP=3;ui.key(KeyEvent.VK_3);check(ui.screen==WIN&&ui.d.wins==1);
        System.out.println("PASS actual Swing selection, mouse, keyboard, action locking, 3x and reduced motion");
    }
    public static void main(String[] args)throws Exception{
        rules();
        SwingUtilities.invokeAndWait(()->{try{screens();}catch(Exception e){throw new RuntimeException(e);}});
    }
}
