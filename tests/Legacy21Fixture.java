package com.it.zuiwen.ui;

import java.util.Random;
import java.nio.file.*;
/** Run with the released 2.1 jar. */
public class Legacy21Fixture {
    public static void main(String[] args)throws Exception{
        Tower t=new Tower("旧塔",new int[]{6,10,4},new Random(0),Loadout.Job.MAGE);
        t.enter(0);Duel d=t.duel;d.enemy.HP=1;d.play(0);d.advance();t.proceed();
        new Market(t).buy(0);
        t.enter(t.node(1,0).foe()>4?0:1);t.decide(0);t.fight();
        Files.write(Path.of("build/legacy21.sav"),SaveGame.capture(t).payload());
    }
}
