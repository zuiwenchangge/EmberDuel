package com.it.zuiwen.ui;

/** 牌的编号以流派分组，每组按 C、B、A、S 排列。百位记录强化等级。 */
final class RaidCards {
    private RaidCards() {}

    private static final String[] NAMES = {
        "打击","防御",
        "裂甲斩","追击","破军","战旗",
        "坚城","壁垒冲击","反震","不落城",
        "毒牙","毒素扩散","毒爆","万毒之主",
        "夜鸦","夺影斩","残月斩","双生影",
        "星火","引燃","炎爆","永燃",
        "霜棱","冰封","碎冰","霜镜",
        "战地包扎","饮血术","星泉","厄运","鸣钟壁垒","镜花毒刺","永夜余火"
    };

    // 只列首个可强化的固定值，毒爆等纯倍率技能不强化。
    private static final int[] BASE = {
        6,5, 5,7,15,0, 8,4,0,0, 4,0,0,0, 4,7,14,0, 4,6,12,0, 5,5,12,0, 0,5,0,0,6,5,7
    };

    static String name(int code) {
        int id=code%100;
        return (id>=33?Forms.get(id).name():NAMES[id]) + (code < 100 ? "" : "+" + code/100);
    }

    static int job(int code) {
        int id = code%100;
        return id>=33?Forms.job(id):id>=30?id-30:id < 2 || id==29 ? -1 : id >= 26 ? id-26 : (id-2)/8;
    }

    enum Kind { ATTACK,SKILL,POWER,CURSE }
    static Kind kind(int code){
        if(code%100>=33)return Forms.get(code%100).type();
        return switch(code%100){
            case 5,9,13,17,21,25 -> Kind.POWER;
            case 1,6,8,11,23,26,28 -> Kind.SKILL;
            case 29 -> Kind.CURSE;
            default -> Kind.ATTACK;
        };
    }

    static int grade(int code) {
        int id = code%100;
        return id>=33?Forms.grade(id):id>=30?3:id < 2 || id==29 ? 0 : id >= 26 ? 1 : 1+(id-2)%4;
    }

    static int cost(int code) {
        if(code%100>=33)return Forms.get(code%100).cost();
        return switch (code%100) {
            case 4,5,9,13,16,17,20,21,24,25 -> 2;
            default -> 1;
        };
    }

    static boolean upgradable(int code) {
        return code >= 0 && code < 300 && code%100 < 60 && base(code%100)>0;
    }

    static int base(int code) {
        int id=code%100;
        return (id>=33?Forms.get(id).base():BASE[id]) + code/100;
    }

    static String desc(int code) {
        int n = base(code);
        if(code%100>=33)return Forms.get(code%100).description(n);
        return switch (code%100) {
            case 0 -> "造成"+n+"点伤害";
            case 1,6 -> "获得"+n+"点护盾";
            case 2 -> "造成"+n+"点伤害。破甲2回合，目标受到的直接伤害提高30%";
            case 3 -> "造成"+n+"点伤害。若目标已破甲，抽1张牌";
            case 4 -> "造成"+n+"点伤害。若目标已破甲，额外造成6点伤害并解除破甲";
            case 5 -> "持续生效。每回合首次击中破甲目标时，恢复1点能量";
            case 7 -> "造成"+n+"点伤害，按护盾值追加最多15点伤害，不消耗护盾";
            case 8 -> "本回合反弹护盾抵挡的伤害，最多反弹18点";
            case 9 -> "持续生效。回合结束时保留一半剩余护盾，最多保留12点";
            case 10 -> "造成"+n+"点伤害，施加2层中毒";
            case 11 -> "使目标的中毒层数翻倍，最多20层。每回合限用一次";
            case 12 -> "消耗目标全部中毒层数，每层造成4点伤害";
            case 13 -> "持续生效。回合结束时，中毒层数不再减少";
            case 14 -> "造成"+n+"点伤害，施加2回合影印。下次命中时追加8点伤害";
            case 15 -> "造成"+n+"点伤害。每回合首次用此牌引爆影印时，恢复1点能量";
            case 16 -> "造成"+n+"点伤害。若目标生命不高于一半，改为"+(n+10)+"点";
            case 17 -> "持续生效。每回合首次引爆影印后，重新施加2回合影印";
            case 18 -> "造成"+n+"点伤害，点燃目标2回合，每回合结束时造成4点伤害";
            case 19 -> "造成"+n+"点伤害。若目标正在燃烧，额外造成4点伤害";
            case 20 -> "造成"+n+"点伤害并消耗燃烧。每剩1回合燃烧，追加5点伤害";
            case 21 -> "持续生效。每回合首次点燃目标时，立即造成4点伤害";
            case 22 -> "造成"+n+"点伤害，施加2回合寒冷。敌人的直接伤害降低30%";
            case 23 -> "获得"+n+"点护盾。消耗寒冷冻结敌人，首领改为攻击伤害降低60%";
            case 24 -> "造成"+n+"点伤害。若目标处于寒冷或冻结状态，改为"+(n+10)+"点";
            case 25 -> "持续生效。冻结敌人后，下回合开始时获得8点护盾";
            case 26 -> "恢复6点生命。使用后移出本场战斗";
            case 27 -> "造成"+n+"点伤害，恢复3点生命。使用后移出本场战斗";
            case 28 -> "抽2张牌";
            case 30 -> "造成"+n+"点伤害，获得5点护盾";
            case 31 -> "造成"+n+"点伤害，施加3层中毒";
            case 32 -> "造成"+n+"点伤害，点燃目标2回合";
            case 29 -> "诅咒牌，无法打出。可在商店移除";
            default -> throw new IllegalArgumentException("未知卡牌 " + code);
        };
    }
}
