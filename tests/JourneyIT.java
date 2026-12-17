package com.it.zuiwen.ui;

import java.awt.event.KeyEvent;
import java.util.Arrays;
import javax.swing.SwingUtilities;
import static com.it.zuiwen.ui.Preview.*;
import static com.it.zuiwen.ui.HomeIT.*;
import static com.it.zuiwen.ui.GamePanel.Screen.*;
import static com.it.zuiwen.db.SaveStore.Slot.*;

public class JourneyIT {
    private static final String NAME="远征旅人";
    private static void prompt(){
        frame(960);
        check(ui.buttons.size()==2&&ui.buttons.containsKey(HomeView.CONFIRM)&&ui.buttons.containsKey(HomeView.CANCEL));
    }
    private static void verify()throws Exception{
        var db=RaidStoreIT.testDb();
        var store=db.saves();
        var classic=SaveGame.capture(SaveTest.sample(NAME,2));
        store.write(AUTO,0,classic);store.write(MANUAL,0,classic);
        SaveTest.login(db,NAME);ui.reduced=true;
        snap("journey-classic",1440);
        tap(RaidView.OPEN);prompt();snap("journey-to-raid",1440);
        ui.key(KeyEvent.VK_2);prompt();escape();
        check(ui.screen==HOME&&store.read().get(AUTO).revision()==1);
        tap(59);check(ui.screen==ROUTE&&ui.d.wins==2);escape();
        snap("journey-pause",1440);
        tap(HomeView.ABANDON);prompt();tap(HomeView.CANCEL);
        check(ui.screen==MENU&&ui.d.wins==2);tap(HomeView.RETURN);
        for(int entry:new int[]{HomeView.CITY,HomeView.LIBRARY,HomeView.VAULT}){
            tap(entry);tap(RaidView.OPEN);prompt();escape();
            check(ui.screen==RAID&&ui.raid.homeVault);escape();
        }
        ui.key(KeyEvent.VK_E);prompt();tap(HomeView.CONFIRM);
        check(ui.raid.selecting()&&!ui.journal.exists(AUTO));
        tap(RaidView.PICK_HERO);tap(1006);tap(RaidView.VAULT);
        snap("journey-storage",1440);
        click(110,39);check(ui.raid.step==RaidView.Step.PACK);
        snap("journey-back",1440);
        tap(1011);if(ui.raid.pending!=null)tap(RaidView.YES);
        check(ui.raid.onMap());escape();
        check(ui.screen==HOME&&ui.journal.raiding());
        tap(7);SaveTest.login(db,NAME);ui.reduced=true;
        snap("journey-raid",1440);
        tap(59);check(ui.raid.onMap());escape();
        var active=store.readRaid();
        tap(11);prompt();snap("journey-to-classic",1440);
        tap(HomeView.CANCEL);check(store.readRaid().revision()==active.revision());
        tap(64);tap(60);prompt();escape();check(ui.screen==SAVES);
        tap(62);prompt();escape();escape();
        check(Arrays.equals(store.readRaid().payload(),active.payload()));
        tap(11);tap(HomeView.CONFIRM);
        check(ui.screen==JOBS&&!RaidCodec.decode(store.readRaid().payload()).active);
        escape();frame(960);check(!ui.buttons.containsKey(59));
        tap(64);tap(60);check(ui.screen==ROUTE);escape();
        tap(HomeView.ABANDON);tap(HomeView.CONFIRM);
        check(ui.screen==HOME&&!ui.journal.exists(AUTO));
        SaveTest.login(db,NAME);frame(960);check(!ui.buttons.containsKey(59));
        check(Arrays.equals(classic.payload(),db.saves().read().get(MANUAL).payload()));
        // 两个窗口分别出发，较旧的版本不能覆盖对方已确认的新局。
        var a=new Journal(db.saves(),NAME);a.refresh(true);
        var b=new Journal(db.saves(),NAME);b.refresh(true);
        var last=db.saves().readRaid();
        var next=RaidCodec.decode(last.payload());next.depart();
        var kept=new RaidItem(2,true);
        var lost=new RaidItem(3,true);
        var insured=new RaidItem("armor","护甲","护盾",2,200);
        insured.insured=true;next.gear.add(insured);
        next.safe.add(kept);next.bag.add(lost);next.gold=123;
        a.depart(last.revision(),next);
        try{b.write(AUTO,classic);throw new AssertionError();}
        catch(java.sql.SQLException stale){check("40001".equals(stale.getSQLState()));}
        a.refresh(true);a.abandonRaid();
        var settled=RaidCodec.decode(db.saves().readRaid().payload());
        check(!settled.active&&settled.gold==0&&settled.bank==next.bank);
        check(settled.vault.stream().anyMatch(i->i.id==kept.id));
        check(settled.vault.stream().anyMatch(i->i.id==insured.id&&!i.insured));
        check(settled.vault.stream().noneMatch(i->i.id==lost.id));
        b.refresh(true);a.write(AUTO,classic);
        try{b.depart(db.saves().readRaid().revision(),next);throw new AssertionError();}
        catch(java.sql.SQLException stale){check("40001".equals(stale.getSQLState()));}
        SaveTest.login(db,NAME);ui.reduced=true;
        tap(HomeView.ABANDON);tap(HomeView.CONFIRM);
        tap(11);ui.key(KeyEvent.VK_E);awaitForm(ui);check(ui.raid.selecting());
        tap(RaidView.PICK_HERO);tap(1006);tap(1011);
        if(ui.raid.pending!=null)tap(RaidView.YES);
        escape();check(ui.screen==HOME&&ui.journal.raiding());
        tap(HomeView.ABANDON);tap(HomeView.CONFIRM);
        frame(960);check(ui.screen==HOME&&!ui.buttons.containsKey(59));
        System.out.println("PASS mode switching, cancellation, vault back, persistence, manual saves and concurrent starts");
    }
    public static void main(String[] args)throws Exception{
        SwingUtilities.invokeAndWait(()->{try{verify();}catch(Exception e){throw new RuntimeException(e);}});
    }
}
