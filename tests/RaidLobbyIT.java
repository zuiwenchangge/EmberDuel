package com.it.zuiwen.ui;

import java.util.Random;
import javax.swing.SwingUtilities;
import static com.it.zuiwen.ui.Preview.*;
import static com.it.zuiwen.ui.RaidView.*;

public class RaidLobbyIT {
    static void tap(int id) {
        frame(960);
        assert ui.buttons.containsKey(id):"missing "+id+" "+ui.buttons.keySet();
        clickButton(id);
        awaitForm(ui);
        assert ui.raid.error.isEmpty():ui.raid.error;
    }
    static int operation(String prefix){
        frame(960);
        for(int j=0;j<ui.raid.actions.size();j++)
            if(ui.buttons.containsKey(FIRST+j)&&ui.raid.actions.get(j).label().startsWith(prefix))return FIRST+j;
        throw new AssertionError(prefix);
    }
    static void run()throws Exception{
        var db=RaidStoreIT.testDb();
        ui=new GamePanel(new Random(7),db);
        ui.reduced=true;
        ui.player="远征旅人";ui.journal=new Journal(db.saves(),ui.player);
        ui.showScreen(GamePanel.Screen.HOME);
        var home=new Raid();
        home.bank=1850;
        home.rng.setSeed(37);
        home.vault.add(new RaidItem(11,true));
        home.vault.add(new RaidItem("armor","暮钟护甲","战斗开始获得护盾",2,600));
        home.vault.add(new RaidItem("potion","治疗药水","恢复生命",1,100));
        for(int i=0;i<10;i++)home.vault.add(RaidFind.treasure((i+3)%7,i%3));
        home.vault.add(new RaidItem(11,true));
        db.saves().readRaid();
        db.saves().writeRaid(0,RaidCodec.encode(home));
        var v=ui.raid;
        tap(OPEN);tap(1004);tap(PICK_HERO);tap(1007);tap(VAULT);
        snap("raid-vault",1440);
        click(110,39);
        assert v.step==Step.PACK;
        tap(VAULT);tap(PACK_DONE);assert v.step==Step.PACK;
        tap(LIBRARY);tap(BACK);assert v.step==Step.PACK;
        tap(LIBRARY);tap(PACK_DONE);assert v.step==Step.PACK;
        tap(VAULT);
        tap(LIBRARY);tap(ITEM+1);tap(operation("出售"));tap(NO);
        assert v.r.vault.size()==14;
        tap(operation("出售"));tap(YES);
        assert v.r.vault.size()==13&&v.r.bank>1850;
        tap(ITEM);tap(operation("入组"));
        tap(VAULT);tap(ITEM);tap(operation("穿戴"));
        tap(ITEM+1);tap(operation("入箱"));tap(BACK);
        tap(ITEM+1);tap(operation("投保"));tap(operation("带入金币 +"));
        assert v.r.fee()==120&&v.r.carry==100;
        tap(1010);tap(NO);
        assert !v.r.wanderer&&v.r.fee()==120;
        snap("raid-packed",1440);
        tap(1011);tap(YES);
        assert v.r.active&&v.r.deck.size()==8&&v.r.deck.get(6).code==14;
        v.r.route.threat=20;
        v.refresh();
        tap(NODE);
        v.r.route.fight.enemyHp=1;
        v.r.route.fight.hand.set(0,0);
        v.refresh();tap(FIRST);
        assert v.spoils()&&v.r.route.remaining()==1;
        snap("raid-loot",1440);
        int gold=v.r.gold;
        tap(BACK);tap(OPEN);
        assert v.spoils()&&v.r.gold==gold;
        tap(DROP);snap("raid-loot-item",1440);tap(BACK);
        tap(TAKE_CARD);snap("raid-loot-cards",1440);
        tap(DECK);assert v.deckOpen;
        tap(DECK_CARD);tap(BACK);tap(DECK);
        assert !v.deckOpen&&v.prize==-1&&v.r.deck.size()==8;
        tap(BAG);tap(BAG);
        tap(FIRST);
        assert v.r.deck.size()==9&&v.r.gold==gold&&v.r.route.rewardCount()==0;
        tap(DECK);frame(960);assert ui.buttons.containsKey(DECK_CARD+8);tap(DECK);
        tap(operation("继续前进"));tap(NO);
        tap(DROP);tap(operation("装包"));
        assert v.r.bag.size()==1;
        tap(operation("继续前进"));
        assert v.onMap()&&v.r.gold==gold;
        System.out.println("RaidLobbyIT OK");
    }
    public static void main(String[] args)throws Exception{
        SwingUtilities.invokeAndWait(()->{try{run();}catch(Exception e){throw new RuntimeException(e);}});
    }
}
