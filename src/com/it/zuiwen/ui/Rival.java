package com.it.zuiwen.ui;

import java.io.Serializable;
import java.util.*;

final class Rival implements Serializable {
    private static final long serialVersionUID=1L;
    static final String[] NAMES={"伊芙琳","雷恩","希露","诺尔","洛西亚","埃德"};
    static final String[] STYLES={"毒刃","铁壁","炽焰","影袭","霜华","破阵"};
    static final String[] TYPES={"寻宝者","拾荒者","商旅","掠夺者","精英","掠夺者"};
    private static final int[] CORE={10,6,18,14,22,2};
    final int kind,job,maxHp;
    final int[] deck;
    final ArrayList<RaidItem> pack=new ArrayList<>();
    int pos,hp;
    boolean scanned;
    final RaidItem gear;
    Rival(int kind,int pos,int stage){
        this.kind=kind;this.pos=pos;
        int base=CORE[kind];job=RaidCards.job(base);
        hp=maxHp=32+stage*9+(job==0?6:0)+(kind==4?7:0);
        deck=new int[]{0,0,1,1,base,base,base+1,stage>0||kind==4?base+2:26+job};
        gear=job==0?new RaidItem("armor","守夜甲","开战获得 4 盾",2,300):
            new RaidItem("sword","余烬短剑","首击伤害 +2",2,350);
        pack.add(new RaidItem(base,true));
        pack.add(gear);
    }
    String name(){return NAMES[kind];}
    String style(){return STYLES[kind]+" · "+TYPES[kind];}
    int value(){return pack.stream().mapToInt(i->i.value).sum();}
    boolean rich(){return value()>=3000;}
    boolean leaving(){return hp*4<=maxHp||rich()||pack.size()>=4;}
    RaidFight fighter(Random rng){
        return new RaidFight(job,hp,0,1,deck,rng.nextLong(),pack.contains(gear)&&job!=0,pack.contains(gear)&&job==0,maxHp);
    }
    RaidItem offer(){
        for(int i=pack.size()-1;i>=0;i--)if(pack.get(i)!=gear&&pack.get(i).physical)return pack.get(i);
        return null;
    }
}
