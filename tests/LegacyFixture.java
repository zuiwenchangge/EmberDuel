package com.it.zuiwen.ui;
import java.nio.file.*;
import java.util.Random;
public class LegacyFixture {
    public static void main(String[] args)throws Exception{
        var t=new Tower("兼容旅人",new int[]{6,10,4},new Random(0));
        t.enter(0);var d=t.duel;
        d.enemy.HP=1;d.play(0);d.advance();t.proceed();t.enter(1);t.decide(0);t.fight();
        System.out.println(d.runSeed+" "+d.enemy.name);
        Files.write(Path.of("build/legacy.sav"),SaveGame.capture(t).payload());
    }
}
