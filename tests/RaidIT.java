package com.it.zuiwen.ui;

import java.util.*;
import javax.swing.SwingUtilities;
import static com.it.zuiwen.ui.Preview.*;
import static com.it.zuiwen.ui.GamePanel.Screen.*;

public class RaidIT {
    static void act(int id) {
        ui.activate(id);awaitForm(ui);
        frame(960);
        assert ui.raid.error.isEmpty():ui.raid.error;
    }
    public static void main(String[] args)throws Exception{
        var db=RaidStoreIT.testDb();
        SwingUtilities.invokeAndWait(()->{
            try{
                ui=new GamePanel(new Random(7),db);
                ui.reduced=true;
                ui.player="远征旅人";ui.journal=new Journal(db.saves(),ui.player);
                ui.showScreen(HOME);
                snap("raid-entry",960);
                assert ui.buttons.containsKey(RaidView.OPEN);
                act(RaidView.OPEN);
                assert ui.screen==RAID;
                snap("raid-town",1440);
                for(int j=0;j<3;j++){
                    int width=new int[]{960,1440,1920}[j];
                    frame(width);clickButton(1003+j);awaitForm(ui);
                    assert ui.raid.r.job==j;
                    snap("raid-select-"+j,1440);
                    for(var b:ui.buttons.entrySet())for(var other:ui.buttons.entrySet())
                        if(b.getKey()<other.getKey())assert !b.getValue().intersects(other.getValue()):b+" "+other;
                    assert !ui.buttons.containsKey(1007)&&!ui.buttons.containsKey(1011);
                    clickButton(RaidView.PICK_HERO);
                    snap("raid-starter-"+j,1440);
                    for(int slot:new int[]{1,2,0}){
                        frame(width);clickButton(1006+slot);awaitForm(ui);
                        assert ui.raid.r.starter==ui.raid.r.starters()[slot];
                        assert ui.raid.step==RaidView.Step.PACK;
                        act(RaidView.BACK);
                    }
                    act(RaidView.BACK);
                }
                ui.key(java.awt.event.KeyEvent.VK_RIGHT);awaitForm(ui);
                assert ui.raid.r.job==0;
                act(RaidView.PICK_HERO);act(1007);
                snap("raid-pack-empty",1440);
                act(RaidView.VAULT);act(RaidView.BACK);
                act(1001);assert ui.raid.r.map==1;act(1000);
                act(1010);clickButton(1011);awaitForm(ui);
                assert ui.raid.pending!=null;
                if(ui.raid.pending!=null)act(RaidView.YES);
                assert ui.raid.r.active;
                snap("raid-map",1440);
                Raid r=ui.raid.r;
                var list=new ArrayList<RaidAction>();r.route.actions(list);
                int battle=-1;
                for(int i=0;i<list.size();i++)if(list.get(i).label().contains("战斗"))battle=i;
                assert battle>=0:list;
                frame(1440);
                clickButton(RaidView.NODE+battle);
                awaitForm(ui);
                assert ui.raid.r.route.floor==1:"点击地图节点没有前进";
                if(ui.raid.pending!=null)act(RaidView.YES);
                assert ui.raid.r.route.fight!=null;
                snap("raid-hand",1440);
                ui.focus=1001;snap("raid-hand-hover",1440);ui.focus=-1;
                clickButton(1000);awaitForm(ui);
                assert ui.raid.r.route.fight.energy==2;
                var hand=new ArrayList<>(ui.raid.r.route.fight.hand);
                act(RaidView.BACK);assert ui.screen==HOME;
                act(RaidView.OPEN);
                var f=ui.raid.r.route.fight;
                assert f.hand.equals(hand)&&f.energy==2;
                while(f.hand.size()<10)f.hand.add(0);
                snap("raid-hand-full",1440);
                for(int width:new int[]{960,1440,1920}){
                    frame(width);
                    for(int i=0;i<10;i++){
                        var hit=ui.buttons.get(1000+i);
                        assert hit!=null;
                        int x=(int)((hit.x+42)*width/1440.);
                        int y=(int)((hit.y+60)*width/1440.);
                        ui.dispatchEvent(new java.awt.event.MouseEvent(ui,java.awt.event.MouseEvent.MOUSE_MOVED,0,0,x,y,0,false));
                        assert ui.focus==1000+i:width+" hand "+i+" focused "+ui.focus;
                    }
                }
                byte[] corrupt=RaidCodec.encode(ui.raid.r);
                corrupt[15]^=2;
                try{RaidCodec.decode(corrupt);throw new AssertionError();}
                catch(java.io.IOException expected){}
                assert db.saves().read().isEmpty();
                act(RaidView.ABANDON);act(RaidView.YES);
                act(RaidView.PICK_HERO);act(1006);
                act(1011);act(RaidView.YES);
                act(RaidView.BAG);
                var entry=db.saves().readRaid();
                db.saves().writeRaid(entry.revision(),corrupt);
                ui.activate(RaidView.RELOAD);awaitForm(ui);
                assert !ui.raid.error.isBlank() && ui.raid.r==null;
                ui.key(java.awt.event.KeyEvent.VK_ESCAPE);
                assert ui.screen==HOME:"读取失败后仍须能返回";
                System.out.println("RaidIT OK");
            }catch(Exception e){throw new RuntimeException(e);}
        });
    }
}
