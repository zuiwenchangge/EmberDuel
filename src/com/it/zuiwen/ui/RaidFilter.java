package com.it.zuiwen.ui;

import java.util.Comparator;
import java.util.List;

/** 只筛选展示列表，保留存档中的物品顺序和动作绑定。 */
final class RaidFilter {
    static final int TYPE=260,RANK=270,ORDER=280,RESET=284;
    static final String[] CARDS={"全部","战士","刺客","法师","通用","未鉴定"};
    static final String[] ITEMS={"全部","宝物","装备","药水","卷轴","钥匙","遗物"};
    static final String[] GRADES={"全部","D","C","B","A","S"};
    int type,rank,order,total;

    void reset(){type=rank=order=0;}
    boolean select(int id,boolean cards){
        if(id==RESET)reset();
        else if(id>=TYPE&&id<TYPE+(cards?CARDS:ITEMS).length){
            type=id-TYPE;
            if(cards&&type==5)rank=0;
        }else if(id>=RANK&&id<=RANK+(cards?5:RaidFind.QUALITY.length)){
            rank=id-RANK;
            if(cards&&rank>0&&type==5)type=0;
        }else if(id>=ORDER&&id<=ORDER+2)order=id-ORDER;
        else return false;
        return true;
    }
    private int category(RaidItem i){
        if(i.card()){
            int job=RaidCards.job(i.code);
            return job<0?4:job+1;
        }
        return switch(i.kind){
            case "mystery","key"->5;
            case "treasure"->1;
            case "relic","relicSeal"->6;
            case "potion"->3;
            case "exit","seal"->4;
            default->2;
        };
    }
    private int level(RaidItem i){
        return i.card()?RaidCards.grade(i.code):RaidFind.tier(i);
    }
    void apply(List<RaidItem> source,List<RaidItem> visible,boolean cards){
        total=0;
        for(var i:source){
            if(i.inLibrary()!=cards)continue;
            total++;
            if(type>0&&category(i)!=type)continue;
            if(rank>0&&(i.kind.equals("mystery")||level(i)!=rank-1))continue;
            visible.add(i);
        }
        if(order!=0)visible.sort(Comparator.comparingInt(i->
                i.kind.equals("mystery")?Integer.MAX_VALUE:order==1?level(i):-level(i)));
    }
}
