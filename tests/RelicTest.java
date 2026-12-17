package com.it.zuiwen.ui;
import java.util.*;
import java.nio.file.*;

public class RelicTest {
    static RaidAction get(Raid r,String group,String prefix){
        var rows=new ArrayList<RaidAction>();r.actions(rows);
        return rows.stream().filter(a->a.group().equals(group)&&a.label().startsWith(prefix)).findFirst()
            .orElseThrow(()->new AssertionError(prefix));
    }
    static void act(Raid r,String group,String prefix){
        var a=get(r,group,prefix);assert a.run()!=null:a;a.run().run();
    }
    static RaidItem physical(int id){
        var i=RaidKit.relic(id);i.physical=true;return i;
    }
    static void transfer()throws Exception{
        var r=new Raid();r.wanderer=true;r.depart();
        act(r,"遗物","选择 嗜血獠牙");
        assert r.kit.has(1)&&!r.kit.worn.get(0).physical;
        assert get(r,"遗物","封印 ").run()==null;
        r.bag.add(RaidKit.stone());
        act(r,"遗物","封印 ");
        var item=r.kit.worn.get(0);
        assert item.physical&&r.bag.isEmpty()&&r.risk()==item.value;
        act(r,"遗物","入箱 ");
        assert !r.kit.has(1)&&r.safe.contains(item);
        r=RaidCodec.decode(RaidCodec.encode(r));
        r.finish(false);
        assert r.vault.size()==1&&r.vault.get(0).id==item.id;
        r.wanderer=false;
        r.vault.add(physical(2));r.vault.add(physical(3));
        act(r,"仓库","激活 嗜血獠牙");act(r,"仓库","激活 贪婪魔戒");
        assert get(r,"仓库","激活 剧毒核心").run()==null;
        r.vault.get(2).slot="保险箱";r.depart();assert !r.active;
        r.vault.get(2).slot="";r.depart();assert r.kit.has(1)&&r.kit.has(2);
        r.finish(false);assert r.vault.size()==1&&r.kit.worn.isEmpty();
        r.depart();act(r,"遗物","选择 幸运银币");r.finish(true);
        assert r.vault.size()==1;
    }
    static void camp(){
        RaidRouteTest.expedition(0,5,run->{
            if(run.route.floor==0)act(run,"遗物","选择 嗜血獠牙");
            if(run.route.floor!=4)return;
            Raid r;
            try{r=RaidCodec.decode(RaidCodec.encode(run));}
            catch(Exception e){throw new AssertionError(e);}
            RivalTest.act(r,"营地");RivalTest.act(r,"拾取封印石");
            act(r,"遗物","封印 ");
            var rows=new ArrayList<RaidAction>();r.route.actions(rows);
            assert rows.stream().noneMatch(a->a.label().startsWith("拾取封印石"));
            RivalTest.act(r,"安全撤离");
            r.wanderer=false;act(r,"仓库","激活 嗜血獠牙");r.depart();
            assert r.active&&r.kit.has(1)&&r.kit.worn.get(0).physical;
        });
    }
    static void combat(){
        var r=new Raid();r.depart();
        for(int i=1;i<=6;i++)r.kit.equip(r,RaidKit.relic(i));
        assert r.maxHp==75&&r.hp==75&&r.kit.worn.size()==6;
        assert r.kit.error(RaidKit.relic(7))!=null;
        r.gold=5700;
        RivalTest.act(r,"战斗");
        var f=r.route.fight;
        assert f.shield==10;
        f.hand.clear();f.hand.add(10);f.hand.add(11);f.poison=14;
        f.play(0);assert f.poison==18;
        f.play(0);assert f.poison==30;
        f.enemyHp=1;f.hp=40;f.hand.clear();f.hand.add(0);
        RivalTest.act(r,"打击");assert r.hp==45;
        assert r.suffer(200)&&r.hp==22&&r.kit.spent;
        assert !r.suffer(200)&&!r.active;
    }
    public static void main(String[] args)throws Exception{
        if(args.length>0){
            var r=RaidCodec.decode(Files.readAllBytes(Path.of(args[0])));
            assert r.active&&r.kit!=null&&r.vault.size()==21;
        }
        transfer();camp();combat();
        System.out.println("RelicTest OK");
    }
}
