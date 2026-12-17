package com.it.zuiwen.ui;

import java.io.Serializable;
import java.util.UUID;

/** 同名物品按实例区分。slot 只表示主城预选位置，出发前物品仍在仓库。 */
final class RaidItem implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final int[] PRICES = {50,200,800,3000,12000};
    private static final int[] POINTS = {1,1,2,3,5};
    final long id = UUID.randomUUID().getMostSignificantBits();
    String kind;
    final int size;
    int value;
    boolean foil;
    String name,desc,slot="";
    int code,insuredCode,forge;
    String forgeBonus(){
        return switch(kind){case "sword"->"1 点首击伤害";case "armor"->"2 点初始护盾";default->"2 点篝火回复";};
    }
    void refine(){
        forge++;
        name=name.split(" · 锻")[0]+" · 锻"+forge;
        desc=switch(kind){
            case "sword"->"首击伤害 +"+(2+forge);
            case "armor"->"开战获得 "+(4+2*forge)+" 盾";
            default->"篝火额外回复 "+(5+2*forge)+" 生命";
        };
    }
    // 格号从 1 开始。旧档缺少这两个字段时自动从空位排起。
    int cell;
    boolean turned;
    boolean physical,initial,insured;

    RaidItem(String kind,String name,String desc,int size,int value) {
        this.kind=kind;
        this.name=name;
        this.desc=desc;
        this.size=size;
        this.value=value;
        physical=true;
    }

    RaidItem(int code,boolean physical) {
        this("card",RaidCards.name(code),RaidCards.desc(code),1,PRICES[RaidCards.grade(code)]);
        this.code=code;
        this.physical=physical;
    }

    boolean relic(){return kind.equals("relic");}
    boolean card() { return kind.equals("card"); }
    boolean inLibrary(){return card()||kind.equals("mystery");}
    // 旧存档中的卡牌描述只作兼容，按牌号和强化等级显示当前规则。
    String effect(){return relic()?(physical?"实体遗物 · ":"临时遗物 · ")+desc:card()?RaidCards.desc(code):desc;}
    String profession(){
        int j=RaidCards.job(code);
        return j<0?"通用":Raid.JOBS[j];
    }
    void identify(){
        if(!kind.equals("mystery"))return;
        kind="card";name=RaidCards.name(code);desc=RaidCards.desc(code);
        value=PRICES[RaidCards.grade(code)]*(foil?2:1);
    }
    boolean equipment() { return kind.equals("sword") || kind.equals("armor") || kind.equals("charm"); }
    boolean wearable() { return equipment() || kind.equals("pack"); }
    boolean protectable() { return physical && !wearable(); }
    int premium() { return (value+4)/5; }
    int points() { return card() ? POINTS[RaidCards.grade(code)] : 0; }

    void upgrade() {
        code+=100;
        name=RaidCards.name(code);
        desc=RaidCards.desc(code);
    }

    String label() {
        if(relic())return (physical?"实体 · ":"临时 · ")+name;
        return card() ? (foil?"闪 · ":"")+"DCBAS".charAt(RaidCards.grade(code))+" "+name : name;
    }

    String info() {
        if (!card()) return (insured ? "已保 " : "")+size+"格 · "+value+"金 · "+desc;
        String origin=initial ? "初始" : physical ? value+"金" : "临时";
        return profession()+" "+RaidCards.cost(code)+"费 · "+origin+" · "+effect();
    }
}
