package com.it.zuiwen.ui;

import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.util.Arrays;
import javax.swing.SwingUtilities;
import static com.it.zuiwen.ui.Preview.*;
import static com.it.zuiwen.ui.GamePanel.Screen.*;

/** 以离屏游戏面板核对逻辑时间、出牌反馈、音效开关与减弱动画。 */
public class FeedbackTest {
    private static boolean audible(Sound sound) {
        byte[] pcm=new byte[Sound.RATE/5];
        sound.mix(pcm);
        return !Arrays.equals(pcm,new byte[pcm.length]);
    }
    private static void verify() throws Exception {
        for(Sound.Cue c:Sound.Cue.values()){
            Sound test=new Sound();
            test.play(c);check(audible(test));
            test.toggleEffects();test.play(c);check(!audible(test));
        }
        Sound score=new Sound();
        score.battle(true);check(audible(score));
        score.toggleMusic();score.mix(new byte[24000]);check(!audible(score));
        ui=example();ui.animatePages=true;
        ui.showScreen(STATS);ui.player="落日旅人";allocate(6,10,4);ui.tick(1060);
        ui.d.special=true;
        frame(1440);
        ui.dispatchEvent(new MouseEvent(ui,MouseEvent.MOUSE_MOVED,0,0,790,644,0,false));
        ui.tick(242);check(ui.focus==1&&ui.hot(1)>.9&&ui.cardAngle>0);
        snap("aim",1440);
        click(790,644);ui.tick(102);snap("ready",960);
        ui.tick(70);snap("launch",960);
        ui.tick(92);check(ui.d.hero.mp==50 && ui.d.enemy.HP==80);
        ui.tick(1);check(ui.d.hero.mp==40 && ui.d.enemy.HP==36 && ui.d.hero.HP==150);
        ui.key(KeyEvent.VK_2);ui.tick(769);check(ui.d.hero.HP==150);
        ui.tick(1);check(ui.d.hero.HP==132);
        ui.tick(48);snap("counter",960);
        ui.tick(426);check(ui.acting&&ui.d.round==1);
        ui.tick(1);check(!ui.acting&&ui.d.round==2);
        ui.key(KeyEvent.VK_M);check(!ui.sound.effects&&ui.sound.musicOn);
        ui.key(KeyEvent.VK_ESCAPE);ui.activate(29);check(!ui.sound.musicOn);
        ui.activate(28);check(ui.sound.effects);
        ui.activate(6);ui.activate(5);ui.key(KeyEvent.VK_2);
        check(ui.screen==WIN && ui.d.wins==1 && ui.d.hero.mp==45 && !ui.acting);
        System.out.println("PASS: "+Sound.Cue.values().length+" cues, independent audio toggles, hover, exact impact frames, reduced mode");
    }
    public static void main(String[] args)throws Exception {
        SwingUtilities.invokeAndWait(()->{
            try{verify();}catch(Exception e){throw new RuntimeException(e);}
        });
    }
}
