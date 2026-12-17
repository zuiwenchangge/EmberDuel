package com.it.zuiwen.ui;

public class SkillTest {
    static void card(Raid r,String prefix){RelicTest.act(r,"探索牌",prefix);}
    static void exploration()throws Exception{
        var r=RivalTest.start(381);var z=r.route.zone;
        int known=Integer.bitCount(z.known);card(r,"C · 洞察");
        assert Integer.bitCount(z.known)==known+2;
        card(r,"C · 疾行");card(r,"B · 隐匿");card(r,"B · 寻宝");
        assert z.seen(z.treasure)&&z.treasure==z.bestSite();
        RivalTest.act(r,"前往 2");assert z.pos==1&&z.turn==0&&!z.haste&&z.stealth==2;
        z.advance(r.route,3);assert z.stealth==0&&z.turn==3;
        r.kit.charges[4]=r.kit.charges[5]=r.kit.charges[6]=2;
        card(r,"A · 空间");assert r.bagSize==16;
        card(r,"A · 时光");assert z.turn==0;
        card(r,"S · 传送至 1");assert z.pos==0&&z.turn==0;
        assert RelicTest.get(r,"探索牌","S ·").run()==null;
        r.deck.add(new RaidItem(23,true));card(r,"冰封");
        z.turn=30;int hp=r.hp;z.advance(r.route,3);
        assert r.hp==hp&&z.stasis==0;
        z.advance(r.route,1);assert r.hp==hp-3&&r.route.threat==2;
        r=RaidCodec.decode(RaidCodec.encode(r));
        assert r.kit.warped&&r.kit.rewound&&r.kit.expanded&&r.kit.iceUsed;
        assert r.kit.combatDeck(r).length==7&&r.kit.combatDeck(r).length==8;
    }
    static void bookAndGate(){
        var r=RivalTest.start(123);var m=r.route;var z=m.zone;
        int pos=0;while(z.sites[pos]!=1)pos++;
        z.pos=pos;
        int before=java.util.Arrays.stream(r.kit.charges).sum();
        RivalTest.act(r,"搜查书架");
        assert java.util.Arrays.stream(r.kit.charges).sum()==before+1;
        r=new Raid();r.depart();m=r.route;m.raise(60);m.title="传送阵";r.gold=800;
        var rows=new java.util.ArrayList<RaidAction>();m.actions(rows);
        assert rows.get(0).label().contains("封锁")&&rows.get(0).run()==null;
        assert rows.get(1).run()!=null;
    }
    static void escalation(){
        var r=new Raid();r.depart();var m=r.route;
        for(String phase:new String[]{"警戒","危险","封锁","极危"}){m.raise(20);assert m.danger().equals(phase);}
        m.raise(25);assert m.threat==100&&r.kit.clock==5;
        for(int i=0;i<5;i++){m.raise(10);assert m.stepDanger();}
        assert r.kit.clock==0&&r.hp==100;
        assert m.stepDanger()&&r.hp==94;
        r.kit.equip(r,RelicTest.physical(2));r.gold=600;
        RelicTest.act(r,"遗物","紧急撤离");assert !r.active&&r.bank==0&&r.vault.size()==1;
        r.depart();r.route.raise(80);RivalTest.act(r,"追猎");
        assert r.route.fight.foe==9&&r.route.fight.enemyShield>=10&&r.route.threat==60;
        r.kit.equip(r,RaidKit.relic(4));var f=r.route.fight;f.hp=1;
        RivalTest.act(r,"结束回合");
        assert r.active&&r.kit.spent&&f.hp==30&&f.hand.size()==5&&f.energy==3;
    }
    public static void main(String[] args)throws Exception{
        exploration();bookAndGate();escalation();System.out.println("SkillTest OK");
    }
}
