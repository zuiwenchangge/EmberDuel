package com.it.zuiwen.ui;

import java.awt.event.KeyEvent;
import java.nio.file.*;
import java.util.Arrays;
import javax.swing.SwingUtilities;
import static com.it.zuiwen.ui.Preview.*;
import static com.it.zuiwen.ui.GamePanel.Screen.*;
import static com.it.zuiwen.ui.SaveTest.*;
import static com.it.zuiwen.ui.Chapter.*;

public class NightTest {
    static void mechanics() throws Exception{
        Tower old=SaveGame.restore("守夜人",Files.readAllBytes(Path.of("build/legacy22.sav")));
        check(old.chapter()==2&&old.region()==BELL&&old.duel.boss()&&old.duel.round==2);
        old=copy(old);
        check(old.duel.effects.rounds()==1&&old.duel.foe==Duel.BOSS);
        old.duel.enemy.HP=1;old.duel.play(0);old.duel.advance();old.proceed();
        check(copy(old).region()==NIGHT);
        for(int n=1;n<=3;n++){
            Tower t=sample(PLAYER,n*10-9);
            for(int lane=0;lane<2;lane++){
                Tower a=copy(t);a.enter(lane);a.decide(0);a.fight();Duel d=a.duel;
                while(d.enemy.isAlive()){d.enemy.HP=1;d.play(0);}
                d.advance();if(d.rewardPending())d.choose(Duel.Reward.REST);a.proceed();a=copy(a);
                check(a.routeCount()>=1&&a.routeCount()<=3);
                for(int j=0;j<a.count(2);j++)check(a.canEnter(j)==a.linked(2,lane,j));
            }
        }
        Tower t=sample(PLAYER,19);t.enter(0);Duel d=t.duel;
        check(!d.elite()&&d.boss()&&d.foe==Duel.QUEEN);
        check(d.counter()==0&&d.enemy.defending);d.advance();t=copy(t);d=t.duel;
        int mp=d.hero.mp;d.play(0);check(!d.enemy.defending);
        d.counter();check(d.hero.mp==mp-5);d.advance();
        check(d.heavy()&&d.threat()>0);
        d.hero.HP=d.hero.maxHP;d.enemy.HP=d.enemy.maxHP/2;
        d.advance();check(d.enraged());d.counter();d.advance();
        d.play(2);check(!d.enemy.defending);mp=d.hero.mp;d.counter();check(d.hero.mp==Math.max(0,mp-10));
        t=sample(PLAYER,29);t.enter(0);Tower other=copy(t);d=t.duel;
        d.play(1);d.counter();d.advance();check(d.interrupted);t=copy(t);d=t.duel;
        var full=other.duel;full.play(0);full.counter();full.advance();
        check(full.heavy()&&!d.heavy()&&full.threat()>d.threat());
        d.play(0);d.counter();d.advance();check(!d.interrupted&&d.round==3);
        d.hero.HP=d.hero.maxHP;int prior=d.enemy.HP;int amount=d.counter();
        check(d.enemy.HP==prior+amount/(d.enraged()?2:4));d.advance();
        d.enemy.HP=1;d.play(1);int money=d.gold;d.advance();d.advance();
        check(d.wins==30&&d.rewardPending()&&d.gold==money+80);
        TowerTest.blocked(t::proceed);
        t=copy(t);t.duel.choose(Duel.Reward.REST);t.proceed();t=copy(t);
        check(t.chapter()==4&&t.region()==BELL&&t.floor()==1);
        System.out.println("PASS 2.2 migration, paths, mirror, mana, rage, interrupted breath, drain and chapter 4");
    }
    static void place(int wins)throws Exception{
        ui.tower=sample(PLAYER,wins);ui.d=ui.tower.duel;ui.player=PLAYER;
        ui.intro=ui.acting=false;ui.showScreen(ROUTE);ui.tick(400);
    }
    static void screens() throws Exception{
        ui=example(0);ui.animatePages=true;place(0);
        byte[] original=SaveGame.capture(ui.tower).payload();
        frame(960);clickButton(96);check(ui.chronicle.active());
        ui.key(KeyEvent.VK_DOWN);ui.tick(280);snap("chronicle",1440);
        for(int i=0;i<3;i++){
            ui.key(KeyEvent.VK_1+i);ui.tick(2000);
            check(ui.chronicle.playing());
            snap("chapter-"+i,960);
            ui.tick(1700);ui.tick(1950);snap("arrival-"+i,i==2?1440:960);
            ui.tick(2350);check(!ui.chronicle.playing()&&ui.chronicle.active());
        }
        ui.key(KeyEvent.VK_ESCAPE);
        check(!ui.chronicle.active()&&Arrays.equals(original,SaveGame.capture(ui.tower).payload()));
        for(int i=0;i<3;i++){
            place(i*10+2);
            snap("land-"+i,960);
            place(i*10+9);
            snap("summit-"+i,1440);
            ui.key(KeyEvent.VK_1);check(ui.screen==PLAY&&ui.chronicle.playing());
            ui.key(KeyEvent.VK_2);ui.tick(1900);check(ui.d.round==1&&!ui.acting);
            ui.key(KeyEvent.VK_ESCAPE);check(!ui.chronicle.active()&&ui.screen==PLAY&&!ui.intro);
            snap("lord-"+i,960);
            ui.key(KeyEvent.VK_2);ui.tick(1520);check(ui.d.round==2);
            snap("lord-turn-"+i,1440);
            ui.key(KeyEvent.VK_1);ui.tick(995);snap("magic-"+i,960);ui.tick(600);
            ui.d.hero.HP=ui.d.hero.maxHP;
            ui.d.enemy.HP=1;ui.key(KeyEvent.VK_1);ui.tick(950);check(ui.acting);ui.tick(250);check(ui.screen==WIN);
            if(ui.d.rewardPending())ui.activate(14);
            ui.activate(10);check(ui.screen==ROUTE&&ui.chronicle.playing());
            ui.key(KeyEvent.VK_SPACE);check(ui.tower.chapter()==i+2&&!ui.chronicle.active());
        }
        ui.reduced=true;place(19);ui.key(KeyEvent.VK_1);check(ui.screen==PLAY&&!ui.chronicle.active());
        place(0);ui.key(KeyEvent.VK_J);ui.key(KeyEvent.VK_2);snap("chronicle-reduced",960);
        ui.key(KeyEvent.VK_SPACE);ui.key(KeyEvent.VK_ESCAPE);ui.key(KeyEvent.VK_ESCAPE);check(!ui.chronicle.active());
        System.out.println("PASS chapter films, gallery, skip, reduced motion and real UI boss actions");
    }
    static void frames(Climb.Capture c,int count)throws Exception{
        for(int f=0;f<count;f++){ui.tick(40);c.frame();}
    }
    // 录制时从测试存档切换章节，按实际帧速播放过场和战斗。
    static void reel(Climb.Capture c)throws Exception{
        place(0);ui.key(KeyEvent.VK_J);frames(c,45);ui.key(KeyEvent.VK_ESCAPE);
        for(int i=0;i<3;i++){
            place(i*10+2);ui.chronicle.start(ui.tower.region(),false);frames(c,138);
            place(i*10+9);frames(c,32);ui.key(KeyEvent.VK_1);frames(c,137);
            ui.key(i==2?KeyEvent.VK_1:KeyEvent.VK_2);frames(c,55);
            ui.key(i==2?KeyEvent.VK_2:KeyEvent.VK_1);frames(c,58);
        }
    }
    public static void main(String[] args)throws Exception{
        mechanics();
        SwingUtilities.invokeAndWait(()->{try{screens();}catch(Exception e){throw new RuntimeException(e);}});
    }
}
