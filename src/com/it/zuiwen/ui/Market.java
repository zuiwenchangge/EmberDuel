package com.it.zuiwen.ui;

import com.it.zuiwen.domain.Consumable;
import static com.it.zuiwen.ui.Loadout.*;

/** 同一层的货架和抽取结果固定。界面、控制台和交易校验共用报价。 */
public final class Market {
    private final Tower tower;
    private final Duel d;
    public Market(Tower tower){this.tower=tower;d=tower.duel;}
    public boolean open(){return tower.phase()==Tower.Phase.MAP&&d.wins>0;}
    public record Offer(String name,String effect,int price,String blocked){}
    private Item gear(){return d.kit.treasure(d.runSeed^d.wins*0xcb3a68dL);}
    public Offer offer(int id){
        if(id<0||id>=8)throw new IllegalArgumentException("商品不存在");
        String name,effect,block="";
        int price;
        if(id<5){
            name=new String[]{"桃子","花酿鸡","蓝晶药剂","神秘装备","余辉印"}[id];
            effect=new String[]{"入包 · 生命 +10","入包 · 生命 +30","即刻恢复 25 蓝量","随机未拥有的稀有及以上装备","遗物 · 进食回蓝 5"}[id];
            price=new int[]{15,35,40,80,150}[id];
            if((d.sold&(1<<id))!=0)block="已售罄";
            else if(id==2&&d.hero.mp==d.hero.maxMP)block="蓝量已满";
            else if(id==3&&gear()==null)block="已集齐";
            else if(id==4&&d.seal)block="已拥有";
        }else{
            int slot=id-5;
            Item item=d.kit.equipped(slot);
            name=item==null?SLOTS[slot]:d.kit.label(item);
            effect=new String[]{"攻击 +1","防御 +1","恢复技能治疗 +2"}[slot];
            price=50+25*d.kit.level(item);
            if(item==null)block="未穿戴";
            else if(d.kit.level(item)==3)block="已满级";
        }
        if(!open())block="未开市";
        if(block.isEmpty()&&d.gold<price)block="金币不足";
        return new Offer(name,effect,price,block);
    }
    public String buy(int id){
        Offer o=offer(id);
        if(!o.blocked.isEmpty())throw new IllegalStateException(o.blocked);
        String feedback="获得 "+o.name;
        switch(id){
            case 0,1 -> d.hero.packageList.add(new Consumable(o.name,id==0?10:30));
            case 2 -> {int gain=Math.min(25,d.hero.maxMP-d.hero.mp);d.hero.mp+=gain;feedback="蓝量 +"+gain;}
            case 3 -> {Item item=gear();d.kit.grant(item,false);feedback="获得 "+item.quality()+" · "+item.title;}
            case 4 -> d.seal=true;
            default -> {Item item=d.kit.equipped(id-5);d.kit.upgrade(item);feedback="强化成功 · "+d.kit.label(item);}
        }
        if(id<5)d.sold|=1<<id;
        d.gold-=o.price;
        d.log.add("夜市  ·  "+feedback+"  ·  金币 -"+o.price);
        return feedback;
    }
}
