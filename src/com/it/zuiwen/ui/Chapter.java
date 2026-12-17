package com.it.zuiwen.ui;

/** 章节顺序和地图连线与渲染器无关，控制台与存档使用同一规则。 */
public enum Chapter {
    BELL("暮钟之塔",Duel.BOSS,"钟声越过燃烧的城墙，北方的冰门应声而开。",
            "钟响三次，连你的名字也会化作灰烬。","沿山道前往钟塔，留意红色的精英据点","蓄力后释放焚天钟鸣，半血后威力提高 20%"),
    FROST("霜镜王庭",Duel.QUEEN,"冰桥映出两个月亮，只有一轮还在移动。",
            "我把黎明封在镜中，等一个敢打碎它的人。","穿越冰川前往王庭，灵泉可以补充蓝量","霜镜抵挡下回合一半伤害，冰棱命中扣蓝 5，狂怒后扣 10"),
    NIGHT("永夜圣殿",Duel.DRAGON,"黑日吞没了最后一线天光，断桥在深渊上交错。",
            "来吧，最后一簇火。让我看看你的光。","越过断桥前往圣殿，提前规划最后一段路","聚能时用攻击技能削弱下次吐息，龙噬命中会吸血");
    public final String title,opening,quote,route,rule;
    public final int boss;
    Chapter(String title,int boss,String opening,String quote,String route,String rule){
        this.title=title;this.boss=boss;this.opening=opening;this.quote=quote;this.route=route;this.rule=rule;
    }
    public static Chapter at(int number){return values()[(number-1)%values().length];}
    public static Chapter fromBoss(int foe){
        return switch(foe){
            case Duel.BOSS -> BELL;
            case Duel.QUEEN -> FROST;
            case Duel.DRAGON -> NIGHT;
            default -> throw new IllegalArgumentException("不是章节首领");
        };
    }
    public String nameOfBoss(){return Duel.foeName(boss);}
    public boolean linked(int row,int from,int to){
        if(row%3!=2)return true;
        return switch(this){
            case BELL -> from==to;
            case FROST -> true;
            case NIGHT -> from!=to;
        };
    }
}
