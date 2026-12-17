package com.it.zuiwen.ui;

import java.awt.image.BufferedImage;
import java.util.HashSet;
import javax.swing.SwingUtilities;
import static com.it.zuiwen.ui.Preview.*;

/** 在隔离的内存牌组中检查三职业的图集、升级牌与跨职业携带。 */
public final class CardArtIT {
    private static void verify() throws Exception {
        ui=example();
        ui.player="远征旅人";
        ui.reduced=true;
        ui.showScreen(GamePanel.Screen.RAID);
        var v=ui.raid;
        var pictures=new HashSet<BufferedImage>();
        String[] heroes={"gpt","claude","gemini"};
        for(int job=0;job<3;job++){
            Raid r=new Raid();
            r.rng.setSeed(84+job);
            r.map=r.job=job;
            r.starter=2+job*8;
            int first=r.starter;
            for(int code:new int[]{0,1,first,first+1,first+2,first+3,first+4,first+5,first+6,first+7,26+job})
                r.vault.add(new RaidItem(code,true));
            v.r=r;
            v.library=v.homeVault=true;
            v.step=RaidView.Step.STORAGE;
            v.refresh();
            snap("cards-"+heroes[job],1440);
            for(var item:r.vault){
                var pic=v.paint.cardArt(item.code);
                check(pic!=null&&pictures.add(pic));
                check(v.paint.cardArt(item.code+100)==pic);
                if(item.code>=2){
                    r.job=(job+1)%3;
                    check(v.paint.cardArt(item.code)==pic);
                    r.job=job;
                }
            }
            v.homeVault=false;
            v.step=RaidView.Step.STARTER;
            v.refresh();
            snap("raid-starter-"+job,1440);
            r.depart();
            var choices=new java.util.ArrayList<RaidAction>();
            r.route.actions(choices);
            choices.stream().filter(a->a.label().contains("战斗")).findFirst().orElseThrow().run().run();
            var hand=r.route.fight.hand;
            hand.clear();
            hand.addAll(java.util.List.of(0,1,first,first+5,first+7));
            v.refresh();
            snap("hand-"+heroes[job],1440);
        }
        check(pictures.size()==33);
        System.out.println("PASS 33 illustrations, cross-class cards, upgrades, starters and hands");
    }
    public static void main(String[] args)throws Exception {
        SwingUtilities.invokeAndWait(()->{
            try{verify();}catch(Exception ex){throw new RuntimeException(ex);}
        });
    }
}
