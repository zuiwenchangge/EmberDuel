package com.it.zuiwen.ui;

import java.util.*;
import java.nio.file.*;

public class CityTest {
    static Raid r;
    static City c;
    static void go(int tab,int section,int index){
        var row=c.rows(r,tab,section).get(index);
        assert row.run()!=null:row;
        row.run().run();
    }
    static void add(int tier,int map){r.vault.add(RaidFind.treasure(tier,map));}
    static void exhibit(int tier,int map){add(tier,map);go(0,map,tier);}
    static void room(String label){
        var choices=new ArrayList<RaidAction>();r.route.actions(choices);
        choices.stream().filter(a->a.label().startsWith(label)&&a.run()!=null)
            .findFirst().orElseThrow(()->new AssertionError(choices)).run().run();
    }
    public static void main(String[] args)throws Exception{
        if(args.length>0){
            var old=RaidCodec.decode(Files.readAllBytes(Path.of(args[0])));
            assert old.city!=null&&old.city.total()==0&&old.active&&old.bag.size()==2;
            if(args[0].contains("31.fixture")){
                assert old.vault.size()==21&&old.bank==3210;
                old.finish(false);
                for(int m=0;m<3;m++)for(int i=0;i<7;i++)old.city.rows(old,0,m).get(i).run().run();
                assert old.city.total()==21&&old.vault.isEmpty()&&old.city.complete(2);
            }
        }
        r=new Raid();c=r.city;
        add(0,0);r.vault.get(0).slot="背包";
        assert c.rows(r,0,0).get(0).run()==null;
        for(int i=0;i<7;i++)exhibit(i,0);
        assert c.total()==7&&c.complete(0)&&r.vault.size()==1;
        assert c.rows(r,0,0).get(0).run()==null;
        r.vault.clear();
        add(2,0);add(2,0);add(3,0);
        go(2,0,1);
        assert r.vault.size()==1&&RaidCards.grade(r.vault.get(0).code)==3;
        assert c.rows(r,2,0).get(1).run()==null;
        r.bank=60000;
        for(int t=0;t<4;t++)for(int m=0;m<3;m++)for(int k=0;k<8;k++)add(t,m);
        for(int i=0;i<7;i++){go(1,0,i);go(1,0,i);assert c.rows(r,1,0).get(i).run()==null;}
        assert r.capacity()==3;
        int n=r.vault.size();go(5,0,0);assert r.vault.size()==n-1;
        go(5,1,0);assert r.vault.size()==n;
        go(4,0,0);
        var gear=r.vault.get(r.vault.size()-1);
        assert gear.equipment();
        go(3,0,0);assert gear.forge==1;gear.slot="装备";
        r.vault.add(new RaidItem(2,true));r.vault.add(new RaidItem(2,true));r.vault.add(new RaidItem(2,true));
        go(3,2,0);assert r.vault.stream().anyMatch(i->i.card()&&i.code==3);
        r.vault.add(new RaidItem(2,true));
        int j=0;for(var row:c.rows(r,3,1)){if(row.item().code==2)break;j++;}
        go(3,1,j);assert r.vault.stream().anyMatch(i->i.card()&&i.code==102);
        r.depart();assert r.active&&r.gold>=10&&r.maxHp==109;
        assert c.rows(r,1,0).stream().allMatch(a->a.run()==null);
        r=RaidCodec.decode(RaidCodec.encode(r));c=r.city;
        assert c.complete(0)&&r.gear.get(0).forge==1;
        var m=r.route;m.floor=5;m.title="营地";
        room("回响");assert m.title.equals("营地");
        m.floor=10;room("挑战");assert m.fight!=null&&m.hidden;
        m.fight.enemyHp=1;m.fight.enemyShield=0;m.fight.hand.clear();m.fight.hand.add(0);
        var boss=RaidCodec.decode(RaidCodec.encode(r));assert boss.route.hidden;
        room("打击");assert m.fight==null&&m.find(0).code==30&&r.bossMask==0;
        room("返回营地");assert m.title.equals("营地");
        for(int code=30;code<=32;code++){
            var f=new RaidFight(code-30,50,0,1,new int[]{code},1L,false,false);
            assert f.playable(0);f.play(0);assert f.energy==2&&f.enemyHp<32;
            assert RaidCards.grade(code)==3;
        }
        System.out.println("CityTest OK");
    }
}
