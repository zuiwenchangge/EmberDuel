package com.it.zuiwen.ui;

import java.awt.event.KeyEvent;
import java.io.IOException;
import java.util.Random;
import javax.swing.SwingUtilities;
import com.it.zuiwen.domain.Consumable;
import static com.it.zuiwen.ui.Preview.*;
import static com.it.zuiwen.ui.GamePanel.Screen.*;
import static com.it.zuiwen.ui.Loadout.*;
import static com.it.zuiwen.ui.Loadout.Item.*;

/** 检查数值预览、换装、技能门槛和独立于三胜奖励的掉落。 */
public class BuildTest {
    private static void effects(){
        Tower t=new Tower("旅人",new int[]{6,10,4},new Random(0),Job.WARRIOR);
        Duel d=t.duel;
        for(int n=1;n<=15;n++)d.kit.collect(n,n==10);
        for(Item item:Item.values())if(!item.relic()&&d.kit.active(item))t.equip(item);
        t.equip(CLOAK);t.equip(FANG);
        d.special=false;
        check(d.threat()==6 && d.damage(0)==23 && d.damage(1)==50);
        d.enemy.attack=5;check(d.threat()==1);
        d.enemy.attack=15;
        d.round=2;
        check(d.threat()==11 && d.damage(0)==20 && d.damage(1)==47);
        d.hero.HP=81;d.enemy.HP=41;
        check(d.damage(0)==20);
        d.hero.HP=80;check(d.damage(0)==24);
        d.enemy.HP=40;check(d.damage(0)==27);
        d.round=3;check(d.damage(0)==32);
        d.round=6;check(d.damage(0)==32);
        d.round=7;check(d.damage(0)==27);
        d.hero.HP=81;
        check(d.damage(1)==50 && d.play(1)==50 && d.hero.HP==71);
        d.encounter(Duel.BOSS);check(d.threat()==0);
        t.selectSkill(3);
        t.equip(RING);check(d.play(2)==22 && d.hero.HP==83);
        t.equip(GEM);check(d.play(2)==16 && d.hero.mp==25);
        d.hero.mp=49;d.play(0);check(d.hero.mp==50);
        System.out.println("PASS: first round, health thresholds, every third round, skill costs and caps");
    }

    private static void mechanics(){
        for(Job job:Job.values()){
            Tower t=new Tower("旅人",new int[]{6,10,4},new Random(0),job);
            Duel d=t.duel;
            check(d.hero.HP==job.hp+60&&d.attack()==job.atk+20&&d.hero.mp==job.mp);
            TowerTest.blocked(()->t.selectSkill(1));
            t.enter(0);TowerTest.blocked(()->t.selectSkill(0));
            TowerTest.blocked(()->t.equip(BLADE));
            for(int i=1;i<=15;i++){
                d.enemy.HP=1;d.play(0);if(d.enemy.isAlive()){check(d.revived);d.enemy.HP=1;d.play(0);}d.advance();
                check(d.rewardPending()==(i%3==0));
                check(d.kit.unlocked(1)==(i>=2)&&d.kit.unlocked(3)==(i>=5));
                int found=d.kit.finds().size();d.advance();check(d.kit.finds().size()==found);
                if(d.rewardPending()){
                    TowerTest.blocked(t::proceed);
                    d.choose(Duel.Reward.REST);
                }
                t.proceed();
                if(i<15){
                    t.enter(t.lane(0));
                    if(t.phase()==Tower.Phase.EVENT){t.decide(0);t.fight();}
                }
            }
            for(Item item:Item.values())if(item.ordinal()<12)check(d.kit.owns(item));
            TowerTest.blocked(()->t.equip(GLASS));
            for(Item item:Item.values())if(!item.relic()&&d.kit.active(item))t.equip(item);
            int base=d.attack();
            for(int i=0;i<5;i++){t.equip(BLADE);check(d.attack()==base+1);t.equip(BLADE);check(d.attack()==base);}
            t.equip(PLATE);check(d.defense()==d.hero.defense+1);
            t.equip(CLOAK);check(!d.kit.active(PLATE)&&d.defense()==d.hero.defense);
            t.equip(FANG);t.equip(GEM);
            for(int i=0;i<4;i++){
                t.selectSkill(i);
                int card=1+i/2;
                check(d.hero.skillList.get(card).equals(job.skill(i).title));
                d.hero.HP=65;d.hero.mp=29;
                d.enemy.HP=d.enemy.maxHP=900;d.enemy.defending=true;
                int expected=d.damage(card);
                int cost=10-d.refund(card);
                int hit=d.play(card);
                check(!d.enemy.defending&&d.hero.mp==29-cost);
                if(card==1)check(hit==expected&&d.enemy.HP==900-hit&&d.hero.HP==55);
                else check(d.enemy.HP==900&&d.hero.HP==55+hit);
            }
            d.hero.HP=40;d.hero.packageList.add(new Consumable("桃子",10));
            check(d.useFood(0)==22);
            d.hero.mp=0;d.play(0);check(d.hero.mp==3);
            t.equip(RING);check(!d.kit.active(GEM));
        }
        System.out.println("PASS: all jobs, 12 skills, gear swapping, stacking, 15 wins and relic collection");
    }

    static void demo(Climb.Capture c)throws IOException{
        ui.player="落日旅人";
        for(Job job:new Job[]{Job.ROGUE,Job.MAGE}){
            ui.activate(11);check(ui.screen==JOBS);
            ui.focus=43+job.ordinal();
            Climb.waitFrames(c,40);
            ui.key(KeyEvent.VK_1+job.ordinal());check(ui.screen==STATS);
            if(c==null)snap("stats-"+job,960);
            for(int i=0;i<20;i++)ui.activate(i<6?21:i<16?23:25);
            ui.activate(12);check(ui.screen==ROUTE);ui.key(KeyEvent.VK_SPACE);
            var d=ui.d;
            check(d.kit.job==job&&!d.kit.owns(BLADE)&&!d.kit.owns(FANG)&&d.wins==0);
            for(int floor=1;floor<=(job==Job.ROGUE?1:8);floor++){
                if(floor==2||floor==3||floor==6||floor==8){
                    Climb.Capture panel=floor==3||floor==6?c:null;
                    ui.key(KeyEvent.VK_C);check(ui.screen==PROFILE);
                    Climb.waitFrames(panel,32);
                    if(floor==6){
                        snap("gear",1440);
                        int equipped=d.kit.active(BLADE)?0:1;
                        click(equipped==0?1120:654,302);
                        check(d.kit.active(equipped==0?FANG:BLADE));
                        Climb.waitFrames(c,18);snap("gear-small",960);
                    }
                    ui.key(KeyEvent.VK_2);
                    Climb.waitFrames(floor==6?c:null,37);
                    if(floor==6)snap("relics",960);
                    ui.key(KeyEvent.VK_3);Climb.waitFrames(panel,32);
                    if(floor==3){
                        snap("skills",960);
                        click(757,224);
                        check(d.kit.selected(1)==Skill.COMET);
                    }
                    if(floor==6){
                        ui.activate(58);check(d.kit.selected(2)==Skill.FLUX);
                        snap("skills-full",1440);
                    }
                    Climb.waitFrames(panel,21);
                    ui.key(KeyEvent.VK_ESCAPE);check(ui.screen==ROUTE);
                }
                Climb.waitFrames(floor==3?c:null,19);
                ui.key(KeyEvent.VK_1);
                if(ui.tower.phase()==Tower.Phase.EVENT){
                    ui.activate(37+TowerTest.choice(ui.tower));ui.key(KeyEvent.VK_ENTER);
                }
                check(ui.screen==PLAY);Climb.Capture battle=floor==1||floor==3?c:null;
                Climb.waitFrames(battle,29);
                ui.key(KeyEvent.VK_C);
                check(ui.screen==PROFILE);frame(960);check(!ui.buttons.containsKey(49));
                ui.key(KeyEvent.VK_C);check(ui.screen==PLAY);
                if(floor==1)snap("fight-"+job,960);
                boolean first=true;
                while(ui.screen==PLAY){
                    int a=TowerTest.action(d);
                    ui.focus=a<3?a:27;
                    Climb.waitFrames(battle,11);
                    if(a>=3){ui.activate(27);ui.activate(30+a-3);}else ui.activate(a);
                    check(ui.acting);
                    Climb.waitFrames(battle,5);
                    if(first&&floor==1)snap("attack-"+job,960);
                    if(first&&floor==3)snap("comet",960);
                    first=false;
                    Climb.waitFrames(battle,35);
                }
                check(ui.screen==WIN&&d.wins==floor);
                if(floor==2){snap("finds",960);Climb.waitFrames(c,40);}
                if(d.rewardPending()){
                    Climb.waitFrames(floor==3?c:null,33);
                    ui.activate(TowerTest.reward(d)==Duel.Reward.REST?15:14);
                }
                Climb.waitFrames(battle,16);
                ui.key(KeyEvent.VK_ENTER);check(ui.screen==ROUTE);
            }
        }
        System.out.println("PASS: job selection, mage and rogue actions, profile and equipment clicks");
    }

    public static void main(String[] args)throws Exception{
        effects();
        mechanics();
        SwingUtilities.invokeAndWait(()->{
            try{ui=example(0);ui.animatePages=true;demo(null);}
            catch(Exception e){throw new RuntimeException(e);}
        });
    }
}
