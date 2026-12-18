package com.it.zuiwen.ui;

import static com.it.zuiwen.ui.RaidCards.Kind;
import static com.it.zuiwen.ui.RaidCards.Kind.*;

/** 旧牌保留原编号。33～56 是六条 C/B/A/S 路线，57～59 是职业辅助牌。 */
final class Forms {
    static final String[][] NAMES={{"破阵","铁壁","狂怒","蓄势"},{"毒刃","影袭","连击","飞刃"},{"炽焰","霜华","雷鸣","星轨"}};
    static final String[][] TIPS={
        {"先使敌人破甲，再用追击过牌，最后打出破军。","先叠护盾再打壁垒冲击，敌人重击前开反震。","怒斩积怒，狮心守住血线。攒满 6 怒再用碎岳。","先架势蓄力，留到下回合用重剑释放。"},
        {"毒牙起手，扩散翻倍，最后用毒爆收尾。","夜鸦施加影印，用夺影斩引爆并返还能量。","用掠风起手，穿插低费牌，第三张打出千袭。","藏锋和刃舞储存飞刃，攒够后用骤雨连续命中。"},
        {"用星火点燃，趁燃烧回合充足时打出炎爆。","先霜棱再冰封，敌人冻结时用碎冰追击。","用引雷和电幕积攒电荷，凑满 3 层就能穿盾。","星种和天环积星，攒满 5 颗再用流星雨。"}};
    static int line(int job,int style){
        return style<2?2+job*8+style*4:33+job*8+(style-2)*4;
    }
    static int randomLine(java.util.Random rng){
        int slot=rng.nextInt(12);
        return line(slot/4,slot%4);
    }
    static boolean series(int id){return id>=2&&id<26||id>=33&&id<57;}
    static int style(int id){return ((id<26?id-2:id-33)%8)/4+(id<26?0:2);}
    static int job(int id){return id>=57?id-57:(id-33)/8;}
    static int grade(int id){return id>=57?1:1+(id-33)%4;}
    static int tile(int id){return id>=57?8:(id-33)%8;}
    record Card(String name,Kind type,int cost,int base,String lines){
        String summary(int n){return lines.replace("#",String.valueOf(n)).replace('|','\n');}
        String description(int n){return summary(n).replace("\n","，");}
    }
    static Card get(int id){return CARDS[id-33];}
    private static final Card[] CARDS={
        new Card("怒斩",ATTACK,1,6,"造成#点伤害|获得2怒，最多6怒"),
        new Card("狮心",SKILL,1,6,"获得#点护盾|每点怒再加1盾|保留怒气"),
        new Card("碎岳",ATTACK,2,12,"造成#点伤害|耗尽怒气|每点怒追加3伤害"),
        new Card("赤焰战魂",POWER,2,0,"每回合开始时|获得2怒和3盾"),
        new Card("凝锋",SKILL,1,5,"获得#点护盾|蓄势4点|下次攻击消耗并增伤"),
        new Card("沉剑式",SKILL,1,7,"蓄势#点|下次攻击消耗并增伤|抽1张牌"),
        new Card("断金",ATTACK,2,14,"造成#点伤害|本次蓄势增伤翻倍"),
        new Card("万剑归宗",POWER,2,0,"每回合开始时|蓄势6点"),
        new Card("掠风",ATTACK,1,5,"造成#点伤害|本回合首张牌时|抽1张牌"),
        new Card("双燕",ATTACK,1,4,"造成#点伤害|本回合非首张牌时|再命中一次"),
        new Card("千袭",ATTACK,1,5,"造成#点伤害|本回合第3张起|改为连续命中3次"),
        new Card("幻步",POWER,2,0,"每回合打出第2张牌|恢复1能量并抽1张"),
        new Card("藏锋",ATTACK,1,5,"造成#点伤害|获得2枚飞刃|最多6枚"),
        new Card("刃舞",SKILL,1,7,"获得#点护盾|获得2枚飞刃"),
        new Card("骤雨",ATTACK,2,8,"造成#点伤害|掷出全部飞刃|每枚造成4点伤害"),
        new Card("千羽",POWER,2,0,"每回合开始时|获得2枚飞刃"),
        new Card("引雷",ATTACK,1,5,"造成#点伤害|电荷+1，满3消耗|并穿盾造成10伤害"),
        new Card("电幕",SKILL,1,7,"获得#点护盾|电荷+2，满3消耗|并穿盾造成10伤害"),
        new Card("落雷",ATTACK,2,11,"造成#点伤害|电荷+3，满3消耗|并穿盾造成10伤害"),
        new Card("雷兽",POWER,2,0,"每次电荷放电时|伤害提高至16|并获得4点护盾"),
        new Card("星种",ATTACK,1,5,"造成#点伤害|获得1颗星，最多5颗"),
        new Card("天环",SKILL,1,6,"获得#点护盾|获得2颗星"),
        new Card("流星雨",ATTACK,2,10,"造成#点伤害|消耗所有星|每颗追加5伤害"),
        new Card("星蚀",POWER,2,0,"每回合开始时|获得1颗星|每颗星提供2盾"),
        new Card("振奋",SKILL,0,4,"获得#点护盾|抽1张牌|本场战斗限用一次"),
        new Card("花隐",SKILL,0,5,"获得#点护盾|恢复1能量|本场战斗限用一次"),
        new Card("灵露",SKILL,0,0,"恢复1能量|抽1张牌|本场战斗限用一次")
    };
}
