package com.it.zuiwen.ui;

import java.util.*;
import javax.swing.SwingUtilities;
import static com.it.zuiwen.ui.Preview.*;
import static com.it.zuiwen.ui.RaidView.*;
import static com.it.zuiwen.ui.RaidFilter.*;
import static com.it.zuiwen.ui.RaidLobbyIT.tap;
import static com.it.zuiwen.ui.RaidLobbyIT.operation;

public class LibraryIT {
    static void run()throws Exception{
        var db=RaidStoreIT.testDb();
        var model=new Raid();model.bank=3250;
        for(int code:new int[]{10,14,11,22,4,3,2,13,16,17,20,6,8,9,7,12,0,1,5,18,23,19,14}){
            var card=new RaidItem(code,true);
            card.desc="打";
            model.vault.add(card);
        }
        model.vault.get(1).foil=true;
        var hidden=new RaidItem("mystery","未鉴定封印牌","在牌库鉴定",1,1200);
        hidden.code=21;
        model.vault.add(hidden);
        for(int i=0;i<12;i++)model.vault.add(RaidFind.treasure(i%7,i%3));
        model.vault.add(new RaidItem("armor","守夜甲","战斗开始时获得4点护盾",2,300));
        db.saves().readRaid();
        db.saves().writeRaid(0,RaidCodec.encode(model));
        SaveTest.login(db,"远征旅人");ui.reduced=true;
        var v=ui.raid;
        tap(HomeView.LIBRARY);
        assert v.supplies.size()==24&&v.supplies.stream().allMatch(RaidItem::inLibrary);
        assert v.supplies.get(0).info().contains("造成4点伤害");
        tap(ORDER+2);
        assert v.supplies.get(23).kind.equals("mystery");
        for(int i=1;i<23;i++)assert RaidCards.grade(v.supplies.get(i-1).code)>=RaidCards.grade(v.supplies.get(i).code);
        snap("library",1440);
        tap(NEXT);tap(TYPE+2);
        assert v.page==0&&v.supplies.stream().allMatch(i->RaidCards.job(i.code)==1);
        tap(RANK+2);assert v.supplies.size()==3;
        snap("library-filtered",1440);
        tap(RANK+1);assert v.supplies.isEmpty();
        tap(RESET);tap(ORDER+1);
        for(int i=1;i<23;i++)assert RaidCards.grade(v.supplies.get(i-1).code)<=RaidCards.grade(v.supplies.get(i).code);
        for(int i=1;i<=5;i++){
            tap(RANK+i);
            assert !v.supplies.isEmpty();
            for(var card:v.supplies)assert card.card()&&RaidCards.grade(card.code)==i-1;
        }
        tap(VAULT);tap(ORDER+2);snap("collections",1440);
        assert v.supplies.size()==13&&v.supplies.stream().noneMatch(RaidItem::inLibrary);
        tap(TYPE+2);assert v.supplies.size()==1&&v.supplies.get(0).equipment();
        tap(BACK);assert db.saves().readRaid().revision()==1;
        tap(HomeView.LIBRARY);tap(TYPE+5);
        assert v.supplies.size()==1;
        tap(ITEM);assert v.cardOpen;
        snap("library-sealed",1440);
        tap(operation("鉴定"));assert v.supplies.get(v.selected).id==hidden.id&&v.supplies.get(v.selected).card();
        assert v.cardOpen;tap(BACK);assert !v.cardOpen;
        tap(TYPE+2);tap(RANK+2);tap(ITEM+2);
        long chosen=v.supplies.get(2).id;
        snap("library-detail",1440);
        assert v.cardOpen&&!ui.buttons.containsKey(ITEM);
        tap(operation("入组"));
        assert !v.cardOpen;
        snap("library-selected",1440);
        var saved=RaidCodec.decode(db.saves().readRaid().payload());
        for(int i=0;i<saved.vault.size();i++){
            var item=saved.vault.get(i);
            assert item.id==model.vault.get(i).id;
            assert item.slot.equals("牌组")== (item.id==chosen);
        }
        tap(BACK);
        for(int seed=0;seed<200;seed++){
            var search=SalvageTest.expedition(seed);SalvageTest.choose(search,"1 · 书架");
            if(search.route.remaining()==0||!search.route.find(0).card())continue;
            ui.showScreen(GamePanel.Screen.RAID);
            v.r=search;v.refresh();
            assert v.actions.stream().anyMatch(a->a.operation().equals("加入牌组"));
            snap("pickup",1440);break;
        }
        System.out.println("PASS filters, D-S ordering, hidden cards, duplicates, old text, collection and pickup");
    }
    public static void main(String[] args)throws Exception{
        SwingUtilities.invokeAndWait(()->{try{run();}catch(Exception e){throw new RuntimeException(e);}});
    }
}
