package com.it.zuiwen.ui;

import java.util.*;
import java.nio.file.*;

public class RivalTest {
    static void act(Raid r,String prefix){
        var list=new ArrayList<RaidAction>();r.route.actions(list);
        list.stream().filter(a->a.label().startsWith(prefix)&&a.run()!=null).findFirst()
            .orElseThrow(()->new AssertionError(prefix+" / "+list)).run().run();
    }
    static Raid start(int seed){
        Raid r=new Raid();r.rng.setSeed(seed);r.wanderer=true;r.depart();
        assert r.route.canExplore();
        r.route.explore();
        return r;
    }
    static RaidFight duel(int job,int... deck){
        var p=new RaidFight(0,100,0,1,new int[]{0,1,2,6,8},5,false,false);
        p.pair(new RaidFight(job,70,0,1,deck,27,false,false,70),false);
        return p;
    }
    public static void main(String[] args)throws Exception{
        if(args.length>0){
            var legacy=RaidCodec.decode(Files.readAllBytes(Path.of(args[0])));
            assert legacy.active&&legacy.route.zone==null&&legacy.route.canExplore();
            assert legacy.vault.size()==21;
        }
        var p=duel(1,10,11,12,0,1);
        assert p.intent().contains("毒")||p.intent().contains("连击"):p.intent();
        assert !p.preview(0).contains("预计");
        p.end();assert p.hp<100&&p.round==2&&!p.history.isEmpty();
        assert p.rival.energy==3&&p.rival.hand.size()==5;
        p=duel(0,0,0,0);p.shield=20;p.end();
        assert p.hp==100&&p.shield==0;
        p=duel(0,0,0,0);p.frozen=true;p.end();assert p.hp==100;
        p=duel(0,0,0,0);p.cold=2;p.end();assert p.hp==88;
        p=duel(0,0,0,0);p.enemyHp=5;p.end();assert p.intent().contains("撤离");
        p.end();assert p.escaped&&p.hp==82;
        Raid r=start(64);var m=r.route;var z=m.zone;
        int n=z.count();assert n==9;
        assert z.turn==0;
        act(r,"前往 2");assert z.turn==1;
        var a=z.contact();assert a!=null;
        var ids=a.pack.stream().map(i->i.id).toList();assert !ids.isEmpty();
        act(r,"发起决斗");assert m.fight.rival!=null;
        var snap=RaidCodec.encode(r);
        var old=RaidCodec.decode(snap);
        for(int j=0;j<20;j++){
            m.fight.intent();m.fight.preview(0);
            var list=new ArrayList<RaidAction>();m.actions(list);
        }
        assert Arrays.equals(snap,RaidCodec.encode(r));
        act(r,"结束回合");act(old,"结束回合");
        assert m.fight.hp==old.route.fight.hp&&m.fight.history.equals(old.route.fight.history);
        m.fight.enemyHp=1;m.fight.enemyShield=0;m.fight.hand.clear();m.fight.hand.add(0);
        act(r,"打击");assert m.fight==null&&m.remaining()==ids.size()&&a.pack.isEmpty();
        assert m.find(0).id==ids.get(0)&&z.turn==3;
        act(r,"装包");assert r.bag.get(0).id==ids.get(0);
        if(m.remaining()>0)act(r,"放弃拾取");
        assert !m.searching();
        for(int j=0;j<4;j++){
            var q=new Raid();q.depart();var route=q.route;
            route.floor=j*5;
            if(j==3)continue;
            route.explore();
            var d=route.zone;
            assert d.count()>=9&&d.count()<=16;
            act(q,"返回主路");assert route.choosing()&&!route.canExplore();
        }
        System.out.println("RivalTest OK");
    }
}
