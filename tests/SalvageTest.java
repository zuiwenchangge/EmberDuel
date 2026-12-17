package com.it.zuiwen.ui;

import java.util.*;
import java.nio.file.*;

public class SalvageTest {
    static RaidItem loot(int n){return new RaidItem("treasure","红 · 金冠","收藏",n,4000);}
    static void choose(Raid r,String prefix){
        var all=new ArrayList<RaidAction>();
        r.route.actions(all);
        all.stream().filter(a->a.run()!=null&&a.label().startsWith(prefix)).findFirst().orElseThrow().run().run();
    }
    static Raid expedition(int seed){
        Raid r=new Raid();r.rng.setSeed(seed);r.wanderer=true;r.depart();choose(r,"物资");return r;
    }
    static void packing()throws Exception{
        Raid r=expedition(41);r.safeSize=4;
        var large=loot(4);var sword=new RaidItem("sword","剑","",2,200);var ring=loot(1);
        r.bag.addAll(List.of(large,sword,ring));
        assert RaidGrid.arrange(r,true);
        assert RaidGrid.mask(12,3,2,2)==0;
        assert !RaidGrid.move(r,large.id,false,3,false);
        assert RaidGrid.move(r,large.id,true,0,false);
        assert !RaidGrid.move(r,sword.id,true,0,false);
        assert r.safe.contains(large)&&r.bag.contains(sword);
        assert RaidGrid.move(r,sword.id,false,3,true);
        assert !RaidGrid.move(r,ring.id,false,7,false);
        assert RaidGrid.move(r,ring.id,false,8,false);
        Raid saved=RaidCodec.decode(RaidCodec.encode(r));
        assert RaidGrid.arrange(saved,false);
        assert saved.bag.get(0).cell==4&&saved.bag.get(0).turned;
        assert saved.bag.get(1).cell==9;
        saved.finish(false);
        assert saved.vault.size()==1&&saved.vault.get(0).id==large.id;
        for(int cap:new int[]{6,12,16,20,25,30}){
            r.bagSize=cap;r.bag.clear();
            for(int i=0;i<cap;i++)r.bag.add(loot(1));
            assert RaidGrid.arrange(r,true);
            assert r.bag.stream().map(x->x.cell).distinct().count()==cap;
        }
    }
    static void swap(){
        Raid r=expedition(23);r.safeSize=4;
        var a=loot(2);var b=loot(2);var gear=new RaidItem("sword","短剑","",2,350);
        r.bag.addAll(List.of(a,gear));r.safe.add(b);
        assert RaidGrid.arrange(r,true);
        assert RaidGrid.move(r,a.id,false,4,true);
        assert RaidGrid.move(r,a.id,true,0,false);
        assert r.safe.equals(List.of(a))&&r.bag.equals(List.of(b,gear));
        assert b.cell==5&&b.turned&&a.cell==1&&!a.turned;
        assert !RaidGrid.move(r,a.id,false,gear.cell-1,gear.turned);
        assert !RaidGrid.move(r,gear.id,true,0,false);
        assert r.safe.equals(List.of(a))&&r.bag.equals(List.of(b,gear));
        assert RaidGrid.move(r,b.id,false,gear.cell-1,gear.turned);
        assert gear.cell==5&&gear.turned&&!b.turned;
    }
    static void search()throws Exception{
        var names=new HashSet<String>();
        for(int i=0;i<7;i++)for(int j=0;j<3;j++){
            var item=RaidFind.treasure(i,j);
            assert RaidFind.tier(item)==i&&item.value>0&&item.size>0;
            names.add(item.name);
        }
        assert names.size()==21;
        var r=expedition(20);
        choose(r,"3 · 贵族柜");
        var m=r.route;
        assert m.remaining()>=2;
        var restored=RaidCodec.decode(RaidCodec.encode(r)).route;
        assert m.remaining()==restored.remaining();
        for(int i=0;i<m.remaining();i++)assert m.find(i).id==restored.find(i).id;
        var offered=new ArrayList<RaidAction>();m.searchChoices(offered,1);
        long id=m.find(1).id;
        offered.stream().filter(a->a.label().startsWith("装包")).findFirst().orElseThrow().run().run();
        assert r.bag.get(0).id==id&&m.remaining()==restored.remaining()-1;
        assert m.find(0).id==restored.find(0).id;
    }
    public static void main(String[] args)throws Exception{
        packing();swap();search();
        if(args.length>0){
            var old=RaidCodec.decode(Files.readAllBytes(Path.of(args[0])));
            assert old.active&&old.bag.size()==2&&old.route.floor==1;
            assert RaidGrid.arrange(old,false)&&old.bag.get(1).cell>0;
        }
        System.out.println("SalvageTest OK");
    }
}
