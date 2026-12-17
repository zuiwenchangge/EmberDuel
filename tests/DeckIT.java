package com.it.zuiwen.ui;

import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.Arrays;
import javax.swing.SwingUtilities;
import static com.it.zuiwen.ui.Preview.*;
import static com.it.zuiwen.ui.RaidView.*;

public class DeckIT {
    private static void inspect(int width,String scene)throws Exception{
        var v=ui.raid;
        var before=RaidCodec.encode(v.r);
        int offset=v.mapOffset,page=v.page;
        String group=v.group;
        frame(width);
        clickButton(DECK);
        check(v.deckOpen);
        snap("deck-"+scene,width);
        int n=v.r.deck.size();
        check(ui.buttons.size()==n+2&&ui.buttons.containsKey(BACK));
        for(int i=0;i<n;i++){
            var area=ui.buttons.get(DECK_CARD+i);
            check(area.x>=0&&area.y>90&&area.getMaxX()<1440&&area.getMaxY()<740);
            for(int j=0;j<i;j++)check(!area.intersects(ui.buttons.get(DECK_CARD+j)));
        }
        for(int key:new int[]{KeyEvent.VK_SPACE,KeyEvent.VK_1,KeyEvent.VK_I,KeyEvent.VK_H,KeyEvent.VK_R})ui.key(key);
        v.click(FIRST);v.click(ABANDON);v.pageBy(1);
        check(!ui.busy&&v.pending==null&&!v.guide&&v.deckOpen);
        clickButton(DECK_CARD+n-1);
        check(v.deckIndex==n-1);
        if(scene.equals("battle"))snap("deck-detail",1440);
        frame(width);clickButton(NEXT);check(v.deckIndex==0);
        ui.key(KeyEvent.VK_LEFT);check(v.deckIndex==n-1);
        ui.key(KeyEvent.VK_ESCAPE);check(v.deckOpen&&v.deckIndex==-1);
        frame(width);clickButton(BACK);
        check(!v.deckOpen&&v.mapOffset==offset&&v.page==page&&group.equals(v.group));
        check(Arrays.equals(before,RaidCodec.encode(v.r)));
    }
    static void run()throws Exception{
        ui=example();ui.player="远征旅人";ui.reduced=true;
        ui.showScreen(GamePanel.Screen.RAID);
        var v=ui.raid;
        var r=v.r=new Raid();r.rng.setSeed(86);r.map=r.job=2;r.starter=18;
        ui.key(KeyEvent.VK_D);check(!v.deckOpen);
        r.depart();v.refresh();
        ui.key(KeyEvent.VK_UP);check(v.mapOffset>0);
        inspect(960,"map");
        v.click(BAG);check(v.inventory);
        inspect(1440,"bag");check(v.inventory);v.click(BAG);
        var choices=new ArrayList<RaidAction>();
        r.route.actions(choices);
        choices.stream().filter(a->a.label().contains("战斗")).findFirst().orElseThrow().run().run();
        v.refresh();
        snap("deck-entry",960);
        for(int x:new int[]{613,646,667}){
            frame(960);click(x,22);check(v.deckOpen);
            ui.key(KeyEvent.VK_ESCAPE);check(!v.deckOpen);
        }
        inspect(1440,"battle");
        ui.key(KeyEvent.VK_D);check(v.deckOpen);
        ui.key(KeyEvent.VK_D);check(!v.deckOpen);
        var full=v.r=new Raid();full.map=full.job=2;full.starter=18;full.depart();
        for(int code:new int[]{118,19,20,21,22,23,24,25,28,29,2,3,4}){
            var card=new RaidItem(code,code%2==0);
            card.foil=code==118;
            full.deck.add(card);
        }
        v.refresh();
        inspect(1920,"full");
        v.homeVault=true;v.refresh();ui.key(KeyEvent.VK_D);check(!v.deckOpen);
        System.out.println("PASS current deck, HUD clicks, card details, isolated keys and unchanged raid");
    }
    public static void main(String[] args)throws Exception{
        SwingUtilities.invokeAndWait(()->{try{run();}catch(Exception e){throw new RuntimeException(e);}});
    }
}
