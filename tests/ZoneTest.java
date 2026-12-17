package com.it.zuiwen.ui;

import java.util.*;
import static com.it.zuiwen.ui.RivalTest.*;

public class ZoneTest {
    public static void main(String[] args)throws Exception{
        int[] stages={0,0,0,0};
        for(int map=0;map<3;map++)RaidRouteTest.expedition(map,20,r->{
            if(!r.route.canExplore())return;
            try{
                var q=RaidCodec.decode(RaidCodec.encode(r));
                q.route.explore();
                var zone=q.route.zone;
                stages[zone.stage]++;
                assert zone.count()==new int[]{9,12,16,16}[zone.stage];
                int n=zone.rivals.size();
                assert n>=new int[]{2,3,4,2}[zone.stage]&&n<=new int[]{3,5,6,3}[zone.stage];
                for(int j=1;j<zone.cols;j++)act(q,"前往 "+(j+1));
                for(int j=1;j<zone.rows;j++)act(q,"前往 "+((j+1)*zone.cols));
                if(zone.stage==3){
                    var options=new ArrayList<RaidAction>();q.route.actions(options);
                    assert options.get(zone.count()+3).run()==null;
                    act(q,"返回主路");assert q.route.abyss();
                }else{
                    act(q,"地下通道撤离");assert !q.active&&q.escapes==1;
                }
            }catch(Exception e){throw new RuntimeException(e);}
        });
        assert Arrays.equals(stages,new int[]{3,3,3,3}):Arrays.toString(stages);
        for(int seed=0;seed<50;seed++){
            var r=start(seed);
            var z=r.route.zone;
            act(r,"前往 2");var a=z.contact();assert a!=null;
            var offer=a.offer();
            r.gold=50000;
            act(r,"买入");assert r.bag.contains(offer)&&!a.pack.contains(offer);
            int initial=r.hp;
            z.advance(r.route,28);assert r.hp==initial;
            z.advance(r.route,1);assert r.hp==initial-3;
            var ids=new HashSet<Long>();ids.add(offer.id);
            for(var b:z.rivals)for(var i:b.pack)assert ids.add(i.id);
            for(var list:z.left)for(var i:list)assert ids.add(i.id);
            for(var list:z.stock)for(var i:list)assert ids.add(i.id);
            r.hp=1;z.advance(r.route,1);assert !r.active&&r.vault.isEmpty();
        }
        var r=start(1);act(r,"前往 2");act(r,"发起决斗");
        var f=r.route.fight;
        f.enemyHp=1;act(r,"结束回合");
        assert f.intent().equals("准备撤离");
        act(r,"结束回合");assert r.route.fight==null&&r.route.remaining()==0&&r.gold==0;
        System.out.println("ZoneTest OK · 12 regions, 50 seeds, purchases, clock, escape and extraction");
    }
}
