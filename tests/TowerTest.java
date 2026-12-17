package com.it.zuiwen.ui;

import java.util.Random;
import java.util.Arrays;
import java.util.EnumSet;
import static com.it.zuiwen.ui.Preview.*;

public class TowerTest {
    static void blocked(Runnable op){
        try{op.run();throw new AssertionError("invalid transition accepted");}
        catch(IllegalStateException expected){ /* expected */ }
    }

    private static void progression(){
        EnumSet<Tower.Event> seen=EnumSet.noneOf(Tower.Event.class);
        for(int seed=0;seed<30;seed++){
            Tower t=new Tower("旅人",new int[]{6,10,4},new Random(seed));
            Duel d=t.duel;
            for(int battle=1;battle<=30;battle++){
                check(t.floor()==1+(battle-1)%10 && t.chapter()==1+(battle-1)/10);
                check(t.routeCount()>=1&&t.routeCount()<=3);
                if(t.floor()==1)check(t.routeCount()==3);
                if(t.floor()==10)check(t.routeCount()==1);
                if(t.floor()%3==2)check(t.routeCount()>=2);
                int lane=t.lane(seed%t.routeCount());
                for(int k=0;k<t.count(t.floor()-1);k++){
                    int unavailable=k;
                    if(!t.canEnter(k))blocked(()->t.enter(unavailable));
                }
                t.enter(lane);blocked(()->t.enter(lane));
                if(t.phase()==Tower.Phase.EVENT){
                    seen.add(t.current().event());
                    blocked(t::fight);
                    t.decide(seed%2);blocked(()->t.decide(0));
                    check(d.hero.HP<=d.hero.maxHP && d.hero.mp<=d.hero.maxMP && d.wins==battle-1);
                    t.fight();
                }
                check(t.phase()==Tower.Phase.BATTLE && d.boss()==(battle%10==0));
                blocked(t::proceed);
                if(d.boss()){
                    int hp=d.hero.HP;
                    check(d.foe==t.region().boss&&!d.elite());
                    check(d.threat()==0 && d.counter()==0 && d.enemy.defending==(d.foe==Duel.QUEEN) && hp==d.hero.HP);
                    d.advance();int power=d.threat();
                    check(power>0 && d.round==2);
                    d.enemy.HP=d.enemy.maxHP/2;
                    check(d.threat()==power);
                    d.advance();check(d.enraged() && d.round==3);
                }
                d.enemy.HP=1;d.play(0);if(d.enemy.isAlive()){check(d.revived);d.enemy.HP=1;d.play(0);}d.advance();d.advance();
                check(d.wins==battle && d.rewardPending()==(battle%3==0));
                if(d.rewardPending()){
                    blocked(t::proceed);
                    int before=d.hero.maxHP;
                    d.choose(Duel.Reward.STRENGTH);d.choose(Duel.Reward.STRENGTH);
                    check(d.hero.maxHP==before+30);
                }
                t.proceed();blocked(t::proceed);
            }
        }
        check(seen.size()==Tower.Event.values().length);
    }
    static int choice(Tower t){
        var h=t.duel.hero;
        int need=h.maxHP-h.HP;
        return switch(t.current().event()){
            case FORGE,BELL,WOLF -> 0;
            case COOK -> need>=40?0:1;
            case HERBS -> need>=30?0:1;
            case WELL -> need>=45?0:1;
        };
    }
    static int action(Duel d){
        if(d.damage(0)>=d.enemy.HP)return 0;
        if(d.playable(1)&&d.damage(1)>=d.enemy.HP)return 1;
        if(d.hero.maxHP-d.hero.HP>=35 && d.hero.HP<90){
            for(int i=4;i>=0;i--)if(d.countFood(i)>0&&d.threat()<(i+1)*10-7)return 3+i;
        }
        return d.playable(1)?1:0;
    }
    static Duel.Reward reward(Duel d){
        return d.hero.HP<75?Duel.Reward.REST:Duel.Reward.STRENGTH;
    }
    static int run(int seed,int[] stats){
        Tower t=new Tower("旅人",stats,new Random(seed));
        Duel d=t.duel;
        while(d.wins<10){
            t.enter(t.lane(0));
            if(t.phase()==Tower.Phase.EVENT){t.decide(choice(t));t.fight();}
            while(d.enemy.isAlive()&&d.hero.isAlive()){
                int a=action(d);
                if(a<=2)d.play(a);else d.useFood(a-3);
                if(d.enemy.isAlive())d.counter();
                d.advance();
            }
            if(!d.hero.isAlive())break;
            if(d.rewardPending())d.choose(reward(d));
            t.proceed();
        }
        return d.wins;
    }
    static void balance(){
        for(int[] stats:new int[][]{{6,10,4},{7,13,0},{4,16,0},{4,12,4},{5,7,8}}){
            int[] results=new int[11];int first=-1;
            for(int seed=0;seed<300;seed++){
                int wins=run(seed,stats);results[wins]++;
                if(wins==10&&first<0)first=seed;
            }
            System.out.println(Arrays.toString(stats)+"  wins: "+Arrays.toString(results)+" first clear "+first);
        }
    }
    public static void main(String[] args)throws Exception{
        progression();balance();
        Tower loss=new Tower("挑战者",new int[]{6,10,4},new Random(7));
        loss.enter(0);
        Duel d=loss.duel;
        d.encounter(Duel.BOSS);
        d.counter();d.advance();d.hero.HP=1;d.counter();d.advance();
        check(!d.hero.isAlive()&&!d.taunt.isBlank()&&d.wins==0&&!d.rewardPending());
        blocked(loss::proceed);
        System.out.println("PASS tower progression");
    }
}
