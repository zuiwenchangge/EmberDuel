package com.it.zuiwen.ui;

import java.nio.file.*;
import java.util.Random;
public class Legacy22Fixture {
    public static void main(String[] args)throws Exception{
        Tower t=new Tower("守夜人",new int[]{10,6,4},new Random(16),Loadout.Job.MAGE);
        t.attune(Loadout.Style.RIME);
        for(int n=1;n<=20;n++){
            t.enter(t.lane(0));
            if(t.phase()==Tower.Phase.EVENT){t.decide(0);t.fight();}
            var d=t.duel;
            if(n==20){
                d.play(1);d.counter();d.advance();
                Files.write(Path.of("build/legacy22.sav"),SaveGame.capture(t).payload());break;
            }
            while(d.enemy.isAlive()){d.enemy.HP=1;d.play(0);}
            d.advance();if(d.rewardPending())d.choose(Duel.Reward.STRENGTH);
            t.proceed();
        }
    }
}
