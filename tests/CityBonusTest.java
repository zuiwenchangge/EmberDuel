package com.it.zuiwen.ui;

import java.util.*;

public class CityBonusTest {
    static Raid sample(int map,int seed){
        Raid r=new Raid();
        r.map=map;r.rng.setSeed(seed);
        for(int t=0;t<7;t++){
            r.vault.add(RaidFind.treasure(t,map));
            r.city.rows(r,0,map).get(t).run().run();
        }
        assert r.city.complete(map)&&r.city.count((map+1)%3)==0;
        assert r.city.bonusHp((map+1)%3)==0&&r.city.bonusGold((map+1)%3)==0;
        r.depart();return r;
    }
    static List<RaidAction> actions(Raid r){
        var rows=new ArrayList<RaidAction>();r.route.actions(rows);return rows;
    }
    static void act(Raid r,String label){
        actions(r).stream().filter(a->a.label().startsWith(label)&&a.run()!=null).findFirst()
            .orElseThrow(()->new AssertionError(label+" / "+actions(r))).run().run();
    }
    public static void main(String[] args)throws Exception{
        for(int m=0;m<3;m++){
            var r=sample(m,20);
            r.hp=30;
            r.route.title="营地";r.route.floor=5;
            act(r,"回响");
            assert r.hp==new int[]{30,45,38}[m]&&r.gold==new int[]{260,10,110}[m];
            assert actions(r).stream().noneMatch(a->a.label().startsWith("回响"));
            r.route.floor=10;act(r,"挑战");
            var f=r.route.fight;
            assert f.foe==Chapter.at(m+1).boss&&f.enemyShield==8+4*m;
            f.hand.clear();f.hand.add(0);f.enemyHp=1;f.enemyShield=0;
            act(r,"打击");act(r,"入箱");act(r,"返回营地");
            assert actions(r).stream().noneMatch(a->a.label().startsWith("挑战"));
            act(r,"安全撤离");
            assert !r.active&&r.vault.size()==1&&r.vault.get(0).code==30+m;
            r.vault.get(0).slot="牌组";r.depart();
            assert r.active&&r.deck.size()==8;
        }
        boolean extra=false,shop=false;
        for(int seed=0;seed<150&&(!extra||!shop);seed++){
            var r=sample(0,seed);act(r,"物资");
            if(!extra&&actions(r).size()>=5){
                for(int j=1;j<=4;j++){
                    act(r,j+" ·");act(r,"放弃拾取");
                }
                assert !r.route.bonusSearch()&&r.route.threat%15==0;
                assert !RaidCodec.decode(RaidCodec.encode(r)).route.bonusSearch();
                extra=true;
            }
            act(r,"离开房间");
            if(actions(r).stream().anyMatch(a->a.label().startsWith("商店")&&a.run()!=null)){
                act(r,"商店");r.gold=300;act(r,"秘药");assert r.gold==9;shop=true;
            }
        }
        assert extra&&shop;
        System.out.println("CityBonusTest OK");
    }
}
