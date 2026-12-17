package com.it.zuiwen.ui;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class RaidTest {
    public static void main(String[] args) throws Exception {
        freeStarts();
        insuredDeath();
        entryLimits();
        mixAndSwap();
        sealAndDelete();
        townAndLoot();
        fullPack();
        upgradedCardSurvivesReload();
        milestones();
        System.out.println("RaidTest OK");
    }

    private static void freeStarts() {
        Raid r = new Raid();
        for (int j = 0; j < 3; j++) {
            r.job = j;
            r.starter = 26 + j;
            r.wanderer = j == 1;
            r.depart();
            assert r.active && r.bank == 0 && r.hp == new int[]{100,85,80}[j];
            assert Arrays.equals(r.codes(), new int[]{0,0,0,1,1,1,26+j});
            assert r.bagSize == (j == 1 ? 12 : 6);
            r.finish(false);
            assert !r.active && r.vault.isEmpty();
        }
    }

    private static RaidItem stage(Raid r, RaidItem item, String slot) {
        item.slot = slot;
        r.vault.add(item);
        return item;
    }

    private static void insuredDeath() {
        Raid r = new Raid();
        RaidItem lost = stage(r,new RaidItem(2,true),"牌组");
        RaidItem kept = stage(r,new RaidItem(2,true),"保险箱");
        RaidItem blade = stage(r,new RaidItem("sword","剑","首击",2,101),"装备");
        stage(r,new RaidItem("armor","甲","护盾",2,250),"装备");
        blade.insured = true;
        blade.code = 2;
        r.bank = 120;
        r.carry = 100;
        r.depart();
        assert !r.active && r.bank == 120 && r.vault.size() == 4;
        r.bank++;
        r.depart();
        assert r.active && r.bank == 0 && r.gold == 100 && r.vault.isEmpty();
        assert lost.id != kept.id && r.safe.contains(kept) && r.deck.contains(lost);
        assert r.equipped("sword") && r.protectedValue() == 301 && r.risk() == 550;
        blade.code = 3;
        click(r,"装备","卸下");
        assert r.bag.contains(blade) && !r.equipped("sword");
        assert actions(r).stream().noneMatch(a -> a.run()!=null && a.label().contains("丢弃") && a.label().contains("剑"));
        r.win(10);
        r.finish(false);
        r.finish(true);
        assert r.vault.size()==2 && r.vault.containsAll(List.of(kept,blade));
        assert r.bank==0 && r.escapes==0 && r.xp[0]==10 && !blade.insured;
        assert blade.code==2;
        kept.slot="牌组";
        r.depart();
        assert r.deck.contains(kept) && r.vault.contains(blade);
        r.gold=450;
        r.finish(true);
        r.finish(true);
        assert r.bank==450 && r.escapes==1 && r.vault.size()==2;
    }

    private static void entryLimits() {
        Raid r = new Raid();
        stage(r,new RaidItem(5,true),"牌组");
        RaidItem extra = stage(r,new RaidItem(2,true),"保险箱");
        r.depart();
        assert !r.active && r.points()==6;
        extra.slot = "背包";
        r.depart();
        assert !r.active;
        r.vault.clear();
        for(int i=0;i<4;i++) stage(r,new RaidItem(2,true),"背包");
        r.depart();
        assert !r.active;
        r.vault.clear();
        RaidItem crown=stage(r,new RaidItem("treasure","金冠","红",4,6000),"保险箱");
        r.depart();
        assert !r.active;
        crown.slot="背包";
        RaidItem pack=stage(r,new RaidItem("pack","行囊","20 格",2,800),"装备");
        pack.code=20;
        r.depart();
        assert r.active && r.bagSize==20;
        r.finish(true);
        assert r.safeSize==2;
        r.wanderer=true;
        r.depart();
        assert r.vault.contains(pack) && r.safeSize==1;
        r.finish(false);
        assert r.safeSize==2;
    }

    private static void mixAndSwap() {
        Raid r = new Raid();
        r.depart();
        assert !r.canEquip(13);
        RaidItem one=new RaidItem(10,false), two=new RaidItem(12,true);
        r.deck.add(one);
        assert !r.canEquip(18) && r.canEquip(12);
        r.deck.add(two);
        assert !r.canEquip(14) && r.canEquip(2);
        r.deck.remove(one);
        click(r,"牌组","入箱");
        assert r.safe.contains(two) && r.canEquip(18);
        RaidItem another=new RaidItem(18,true);
        r.bag.add(another);
        click(r,"对调","");
        assert r.bag.contains(two) && r.safe.contains(another);
        r.route.fight = new RaidFight(0,100,0,1,r.codes(),31,false,false);
        assert actions(r).isEmpty();
        r.route.fight=null;
        while(r.deck.size()<20) r.deck.add(new RaidItem(2,false));
        assert !r.canEquip(2) && r.canMix(2);
    }

    private static void sealAndDelete() {
        Raid r = new Raid();
        r.depart();
        RaidItem seal = new RaidItem("seal","封印卷","B",1,400);
        seal.code=2;
        r.bag.add(seal);
        assert actions(r).stream().noneMatch(a -> a.run()!=null && a.label().startsWith("封印 "));
        RaidItem temp = new RaidItem(103,false);
        r.deck.add(temp);
        click(r,"牌组","封印 ");
        assert temp.physical && temp.code==103 && r.bag.isEmpty();
        for(int i=0;i<2;i++){
            ArrayList<RaidAction> options = new ArrayList<>();
            r.deleteActions(options,()->{});
            options.get(0).run().run();
        }
        ArrayList<RaidAction> options = new ArrayList<>();
        r.deleteActions(options,()->{});
        assert options.stream().noneMatch(a -> a.run()!=null);
        r.finish(true);
        assert r.vault.equals(List.of(temp));
    }

    private static void upgradedCardSurvivesReload() throws Exception {
        Raid r=new Raid();
        r.depart();
        RaidItem temp=new RaidItem(3,false);
        RaidItem low=new RaidItem("seal","C 卷","",1,100);
        RaidItem high=new RaidItem("seal","A 卷","",1,900);
        low.code=1;
        high.code=3;
        r.deck.add(temp);
        r.bag.add(low);
        assert actions(r).stream().noneMatch(a->a.run()!=null && a.label().startsWith("封印 "));
        r.safe.add(high);
        assert actions(r).stream().noneMatch(a->a.run()!=null && a.label().startsWith("封印 "));
        click(r,"保险箱","装包");
        for(int n=0;n<=3;n++) {
            ArrayList<RaidAction> options=new ArrayList<>();
            r.upgradeActions(options,()->{});
            var upgrade=options.stream().filter(a->a.label().contains("追击")).findFirst();
            if(n==3) assert upgrade.isEmpty();
            else upgrade.orElseThrow().run().run();
        }
        click(r,"牌组","封印 ");
        assert r.bag.equals(List.of(low));
        click(r,"牌组","入箱");
        Raid restored=RaidCodec.decode(RaidCodec.encode(r));
        byte[] before=RaidCodec.encode(restored);
        actions(restored);
        assert Arrays.equals(before,RaidCodec.encode(restored));
        restored.finish(false);
        assert restored.vault.size()==1;
        RaidItem kept=restored.vault.get(0);
        assert kept.id==temp.id && kept.code==303 && kept.physical;
    }

    private static void milestones() {
        Raid r = new Raid();
        for(int i=0;i<5;i++){r.depart();r.finish(true);}
        assert r.safeSize==3;
        for(int i=0;i<3;i++) {
            r.map=i;
            r.depart();
            r.win(60);
            r.finish(true);
            assert r.safeSize==(i==2 ? 6 : 4);
        }
        assert r.xp[0]==180 && r.bossMask==7;
    }

    private static void townAndLoot() {
        Raid r=new Raid();
        RaidItem blade=new RaidItem("sword","铁剑","首击 +2",2,350);
        RaidItem rare=new RaidItem(16,true), other=new RaidItem(3,true);
        r.vault.addAll(List.of(blade,rare,other));
        r.bank=170;
        click(r,"出征","刺客");
        click(r,"出征","夜鸦");
        click(r,"仓库","入组 A");
        click(r,"仓库","入组 B");
        click(r,"仓库","穿戴");
        click(r,"整备","投保");
        click(r,"整备","带入金币 +");
        assert r.points()==5 && r.risk()==3900 && r.fee()==70;
        assert r.vault.size()==3 && r.bank==170;
        click(r,"出征","确认出发");
        assert r.active && r.deck.size()==9 && r.deck.get(6).code==14;
        assert r.gold==100 && r.bank==0 && r.equipped("sword");
        RaidItem banner=new RaidItem(5,true);
        ArrayList<RaidItem> loot=new ArrayList<>(List.of(banner));
        ArrayList<RaidAction> out=new ArrayList<>();
        r.takeActions(out,loot);
        assert out.stream().noneMatch(a->a.run()!=null && a.label().startsWith("入组"));
        out.stream().filter(a->a.label().startsWith("入箱")).findFirst().orElseThrow().run().run();
        assert loot.isEmpty() && r.safe.contains(banner);
        r.finish(false);
        assert r.vault.size()==2 && r.vault.containsAll(List.of(blade,banner));
        click(r,"出征","战士");
        click(r,"仓库","入组 S");
        click(r,"出售","出售 铁剑");
        assert r.bank==350 && r.vault.equals(List.of(banner));
        click(r,"出征","确认出发");
        assert r.deck.contains(banner);
    }

    private static void fullPack() {
        Raid r=new Raid();
        r.depart();
        RaidItem pack=new RaidItem("pack","行囊","12 格",2,240);
        pack.code=12;
        RaidItem card=new RaidItem(2,true);
        r.bag.add(pack);
        r.safe.add(card);
        click(r,"背包","穿戴");
        assert r.bagSize==12;
        r.bag.add(new RaidItem("treasure","金冠","红",4,4000));
        r.bag.add(new RaidItem("potion","秘药","回血",1,150));
        assert actions(r).stream().noneMatch(a->a.run()!=null && a.label().startsWith("卸下"));
        r.hp=94;
        click(r,"背包","使用");
        assert r.hp==100;
        click(r,"装备","卸下");
        assert r.bagSize==6 && r.used(r.bag)==6;
        assert actions(r).stream().noneMatch(a->a.run()!=null && a.label().startsWith("装包"));
        RaidAction move=actions(r).stream().filter(a->a.label().startsWith("入组")).findFirst().orElseThrow();
        r.route.fight=new RaidFight(0,100,0,1,r.codes(),37,false,false);
        move.run().run();
        assert r.safe.contains(card) && !r.deck.contains(card);
    }

    private static ArrayList<RaidAction> actions(Raid r) {
        ArrayList<RaidAction> out = new ArrayList<>();
        r.actions(out);
        return out;
    }
    private static void click(Raid r,String group,String prefix) {
        actions(r).stream().filter(a -> a.group().equals(group) && a.label().startsWith(prefix)
            && a.run()!=null).findFirst().orElseThrow().run().run();
    }
}
