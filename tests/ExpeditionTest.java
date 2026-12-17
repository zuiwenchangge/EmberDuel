package com.it.zuiwen.ui;

import java.awt.event.KeyEvent;
import java.nio.file.*;
import java.util.*;
import javax.swing.SwingUtilities;
import static com.it.zuiwen.ui.GamePanel.Screen.*;
import static com.it.zuiwen.ui.Preview.*;
import static com.it.zuiwen.ui.SaveTest.copy;
import static com.it.zuiwen.ui.TowerTest.blocked;

public class ExpeditionTest {
    private static void elites()throws Exception{
        Set<Integer> seen=new HashSet<>();
        for(int seed=0;seed<150;seed++){
            var t=new Tower("旅人",new int[]{6,10,4},new Random(seed));
            t.enter(0);
            var d=t.duel;
            d.enemy.HP=1;d.play(0);d.advance();t.proceed();
            check(d.gold==24);
            for(int row:new int[]{1,4,7})check((t.node(row,0).foe()>4)!=(t.node(row,1).foe()>4));
            t.enter(t.node(1,0).foe()>4?0:1);
            t.decide(0);t.fight();
            var closed=new Market(t);
            blocked(()->closed.buy(0));
            if(!seen.add(d.foe))continue;
            int first=d.threat();
            if(d.foe==6||d.foe==7){
                Tower tagged=copy(t);
                for(int i=1;i<(d.foe==6?3:4);i++)tagged.duel.advance();
                check(copy(tagged).duel.threat()==tagged.duel.threat());
            }
            switch(d.foe){
                case 5 -> {d.enemy.HP=30;d.counter();check(d.enemy.HP==30+first*3/10);}
                case 6 -> {d.advance();d.advance();check(d.counter()==0&&d.enemy.defending);d.advance();d.play(2);check(!d.enemy.defending);}
                case 7 -> {d.advance();d.advance();d.advance();check(d.threat()==first*2);}
                case 8 -> {d.enemy.HP=1;d.advance();check(d.enraged()&&d.threat()==first*14/10);}
                case 9 -> {
                    d.enemy.HP=1;d.play(0);check(d.revived&&d.enemy.HP==d.enemy.maxHP/3);
                    d.counter();d.advance();t=copy(t);d=t.duel;check(d.revived&&d.wins==1);
                }
                default -> throw new AssertionError();
            }
            d.enemy.HP=1;d.play(0);d.advance();d.advance();
            check(d.gold==84&&d.wins==2&&d.eliteLoot!=null&&d.kit.owns(d.eliteLoot));
            check(copy(t).duel.kit.finds().equals(d.kit.finds()));
        }
        check(seen.size()==5);
    }
    private static void market()throws Exception{
        Tower t=SaveTest.sample("商人",1);
        var m=new Market(t);var d=t.duel;
        int count=d.countFood(0);
        blocked(()->m.buy(1));m.buy(0);blocked(()->m.buy(0));
        check(d.gold==9&&d.countFood(0)==count+1);
        check(new Market(copy(t)).offer(0).blocked().equals("已售罄"));
        d.gold=1000;d.hero.mp=d.hero.maxMP;
        blocked(()->m.buy(2));d.hero.mp-=10;m.buy(2);check(d.hero.mp==d.hero.maxMP);
        m.buy(1);m.buy(3);m.buy(4);blocked(()->m.buy(4));
        int a=d.attack();
        for(int i=1;i<=3;i++){m.buy(5);check(d.attack()==a+i);}
        blocked(()->m.buy(5));
        check(d.gold==470);
        t=copy(t);d=t.duel;
        check(d.seal&&d.attack()==a+3&&d.gold==470);
        var weapon=d.kit.equipped(0);t.equip(weapon);check(d.kit.bonus(0)==0);
        t.equip(weapon);check(d.kit.bonus(0)==3);
        t.enter(0);t.decide(0);t.fight();
        d.hero.HP-=10;d.hero.mp=0;d.useFood(0);check(d.hero.mp==5);
    }
    static void screens()throws Exception{
        ui=example(0);ui.tower=SaveTest.sample("旅人",1);ui.d=ui.tower.duel;
        ui.showScreen(ROUTE);snap("expedition-map",960);
        ui.key(KeyEvent.VK_B);check(ui.screen==SHOP);snap("market-early",960);
        click(550,167);check(ui.d.gold==9);ui.key(KeyEvent.VK_ESCAPE);check(ui.screen==ROUTE);
        ui.tower=SaveTest.sample("旅人",7);ui.d=ui.tower.duel;
        ui.d.hero.mp=5;ui.key(KeyEvent.VK_B);snap("market",1440);snap("market-small",960);
        ui.key(KeyEvent.VK_4);check(ui.d.sold==8);snap("purchase",960);
        ui.key(KeyEvent.VK_ESCAPE);ui.key(KeyEvent.VK_C);ui.key(KeyEvent.VK_4);snap("expedition-gear",960);
        ui.key(KeyEvent.VK_ESCAPE);ui.key(KeyEvent.VK_ESCAPE);check(ui.screen==MENU);
        ui.activate(91);ui.activate(91);check(ui.speed==3);snap("expedition-menu",960);ui.activate(5);
        for(int foe=5;foe<=9;foe++){
            ui.d.encounter(foe);ui.showScreen(PLAY);ui.intro=false;
            snap("elite-"+foe,960);
            ui.activate(0);
            for(int f=0;f<6;f++){ui.tick(90);frame(960);}
            check(!ui.acting&&ui.d.round==2);
        }
        ui.tower=SaveTest.sample("旅人",1);ui.d=ui.tower.duel;var t=ui.tower;
        t.enter(t.node(1,0).foe()>4?0:1);t.decide(0);t.fight();
        ui.d.enemy.HP=1;ui.activate(0);ui.tick(530);
        if(ui.d.enemy.isAlive()){ui.d.enemy.HP=1;ui.activate(0);ui.tick(530);}
        check(ui.screen==WIN);snap("elite-reward",960);
    }
    public static void main(String[] args)throws Exception{
        Tower old=SaveGame.restore("兼容旅人",Files.readAllBytes(Path.of("build/legacy.sav")));
        check(old.duel.gold==24&&old.floor()==2&&copy(old).duel.foe==3&&old.duel.wins==1);
        elites();market();
        SwingUtilities.invokeAndWait(()->{try{screens();}catch(Exception e){throw new RuntimeException(e);}});
        System.out.println("PASS legacy, 5 elites, market, upgrades, UI and 3x");
    }
}
