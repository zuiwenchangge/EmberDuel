package com.it.zuiwen.ui;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import javax.swing.SwingUtilities;
import static com.it.zuiwen.ui.Preview.*;

public class RecoilIT {
    static void poses(Art art)throws Exception{
        for(int impact:new int[]{248,265})for(int n=2;n<=5;n++){
            int extra=(n-1)*Combo.GAP;
            for(int ms=0;ms<=extra+380;ms++){
                var c=new Combo(impact+ms,impact,extra);
                for(boolean heavy:new boolean[]{false,true})for(boolean block:new boolean[]{false,true}){
                    if(ms>0&&ms<=extra&&ms%Combo.GAP==0){
                        var prior=new Combo(impact+ms-1,impact,extra);
                        check(Math.abs(prior.recoil(!block,heavy,false)-c.recoil(block,heavy,false))<.001);
                        check(c.recoil(block,heavy,false)>0);
                    }
                    for(var hero:art.attacks){
                        int f=hero.reaction(c,heavy,block,false);
                        if(c.linking())check(f>=14&&f<=17);
                        if(ms==extra+380)check(f==-1);
                        if(ms==extra+140)check(hero.reaction(c,heavy,block,true)==16);
                    }
                    for(var monster:art.monsters){
                        int f=monster.reaction(c,heavy,block,false);
                        if(c.linking())check(f>=6&&f<=8);
                        if(ms==extra+380)check(f==0);
                        if(ms==extra+140)check(monster.reaction(c,heavy,block,true)==7);
                    }
                }
            }
        }
        int[] times={0,85,170,245,349,439,440,537,644,820};
        var sheet=new BufferedImage(160*times.length,142*7,BufferedImage.TYPE_INT_RGB);
        for(int row=0;row<7;row++)for(int k=0;k<times.length;k++){
            var g=sheet.createGraphics();
            g.translate(160*k,row*142);g.clipRect(0,0,160,142);
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.setColor(k%2==0?new Color(0x1c2540):new Color(0x232d47));g.fillRect(0,0,160,142);
            var c=new Combo(248+times[k],248,440);
            if(row<4)art.attacks[row==3?1:row].react(g,89,132,121,c,true,row==3&&k<6,false);
            else art.monsters[new int[]{7,3,6}[row-4]].react(g,66,131,116,c,true,false,false);
            g.dispose();
        }
        ImageIO.write(sheet,"png",new File("evidence/recoil-grid.png"));
    }
    static void verify()throws Exception{
        ui=example();ui.reduced=false;
        poses(ui.arena.art);
        ui.showScreen(GamePanel.Screen.RAID);
        var f=ComboIT.setup(7);
        var first=DiscardIT.begin(0);
        ui.tick(248+405);check(first.visible().enemyHp==48);snap("foe-between",1440);
        ui.tick(35);check(first.visible().enemyHp==40);
        ui.tick(600);
        var reply=DiscardIT.begin(4);
        ui.tick(248+405);check(reply.visible().hp==f.hp-9);snap("hero-between",1440);
        ui.tick(35);check(reply.visible().hp==f.hp-18);
        ui.tick(600);
        f=ComboIT.setup(7);f.enemyShield=7;f.enemyHp=6;
        var blocked=DiscardIT.begin(0);
        ui.tick(248+405);check(blocked.visible().enemyHp==6);snap("guard-between",960);
        ui.tick(35);check(blocked.visible().enemyHp==0);
        ui.tick(350);snap("final-fall",960);
        ui.tick(600);check(ui.raid.motion==null);
        System.out.println("PASS uninterrupted recoil for 3 heroes and 12 enemies, guard transitions, final recovery and lethal follow-up");
    }
    public static void main(String[] args)throws Exception{
        SwingUtilities.invokeAndWait(()->{try{verify();}catch(Exception e){throw new RuntimeException(e);}});
    }
}
