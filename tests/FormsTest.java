package com.it.zuiwen.ui;

import java.nio.file.*;
import java.util.*;

public class FormsTest {
    static RaidFight fight(int job,int... hand){
        var f=new RaidFight(job,80,8,1,new int[]{0,1,0,1,0,1,0},45,false,false);
        f.hand.clear();for(int code:hand)f.hand.add(code);
        f.enemyMax=f.enemyHp=300;f.dummy=true;f.energy=20;
        return f;
    }
    static void play(RaidFight f,int count){
        for(int i=0;i<count;i++){
            assert f.playable(0):f.hand;
            int life=f.enemyHp;
            f.preview(0);assert f.enemyHp==life;
            f.play(0);
        }
    }
    static void combos(){
        var f=fight(0,33,33,33,33,34,35);
        play(f,5);assert f.fury==6&&f.shield==14;
        play(f,1);assert f.fury==0&&f.enemyHp==246;
        f=fight(0,37,38,39,0);play(f,3);assert f.enemyHp==264&&f.charge==0;
        play(f,1);assert f.enemyHp==258;
        f=fight(1,41,42,43);play(f,2);assert f.impacts.size()==2;
        play(f,1);assert f.impacts.size()==3&&f.enemyHp==272;
        f=fight(1,45,46,47);play(f,3);assert f.impacts.size()==5&&f.enemyHp==271&&f.blades==0;
        f=fight(1,45,47);f.enemyHp=15;play(f,2);assert f.impacts.size()==2&&f.enemyHp==0;
        f=fight(2,49,50,51);f.enemyShield=60;play(f,3);
        assert f.enemyHp==280&&f.enemyShield==44&&f.volts==0;
        f=fight(2,53,54,54,55);play(f,4);assert f.stars==0&&f.enemyHp==260;
        f=fight(0,36,40,48,56);play(f,4);f.end();
        assert f.shield==5&&f.fury==2&&f.charge==6&&f.blades==2&&f.stars==1;
        f=fight(1,44,0,0);play(f,2);assert f.energy==18;
        f=fight(2,52,51);play(f,2);assert f.enemyHp==273&&f.shield==4;
        f=fight(1,57,58,59);play(f,3);assert f.energy==22&&f.exhaust.size()==3&&f.shield==9;
        f=new RaidFight(0,80,9,1,new int[]{0},332,false,false);
        f.enemyHp=2;f.play(0);assert f.revived()&&f.damageDealt==2;
        f=fight(1,42,43);f.relics=1<<5;play(f,1);assert f.enemyHp==292;
        play(f,1);assert f.enemyHp==287;
    }
    static void expedition()throws Exception{
        var names=new HashSet<String>();
        for(int code=0;code<60;code++){
            assert names.add(RaidCards.name(code));
            assert !RaidCards.desc(code).isBlank();
            if(code<33)continue;
            int job=RaidCards.job(code);
            assert job>=0&&job<3;
            var item=new RaidItem(code,true);
            if(RaidCards.upgradable(code)){
                item.upgrade();assert RaidCards.base(item.code)==RaidCards.base(code)+1;
                assert !item.effect().equals(RaidCards.desc(code));
            }
            var f=fight(job,item.code);play(f,1);
            if(RaidCards.kind(code)==RaidCards.Kind.POWER){
                f.hand.add(0,code);assert !f.playable(0);
            }
        }
        for(int job=0;job<3;job++)for(int slot=3;slot<6;slot++){
            var r=new Raid();r.job=job;r.starter=r.starters()[slot];r.depart();
            assert r.active&&r.deck.size()==7&&r.deck.get(6).code==r.starter;
            RivalTest.act(r,"战斗");
            var m=r.route;var f=m.fight;f.hand.clear();f.hand.add(r.starter);f.hand.add(0);
            RivalTest.act(r,RaidCards.name(r.starter));
            r=RaidCodec.decode(RaidCodec.encode(r));m=r.route;
            assert f.effects(false).equals(m.fight.effects(false));
            m.fight.enemyHp=1;RivalTest.act(r,"打击");
            assert m.rewardCount()==3;
            assert m.rewardCode(0)==(slot<5?r.starter+1:33+8*job);
            assert m.rewardCode(0)!=m.rewardCode(1)&&m.rewardCode(1)!=m.rewardCode(2);
            if(slot<5){
                int line=r.starter;
                r.deck.add(new RaidItem(line+1,false));
                m.floor=3;m.fight=fight(job,0);m.fight.enemyHp=1;
                RivalTest.act(r,"打击");
                assert m.rewardCode(0)==line+2;
            }
        }
        var r=new Raid();r.depart();
        assert !r.canMix(44)&&r.canMix(43);
        r.deck.add(new RaidItem(43,true));assert !r.canMix(49);
    }
    public static void main(String[] args)throws Exception{
        if(args.length>0){
            var r=RaidCodec.decode(Files.readAllBytes(Path.of(args[0])));
            assert r.active&&r.vault.size()==21&&r.bank==3210;
            RivalTest.act(r,"战斗");assert r.route.fight.hand.size()==5;
        }
        combos();expedition();
        System.out.println("PASS all 60 IDs, upgrades, six new builds, preview, powers, rewards, mix and save roundtrip");
    }
}
