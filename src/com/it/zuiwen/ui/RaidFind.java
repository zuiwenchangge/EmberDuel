package com.it.zuiwen.ui;

import java.awt.Color;
import static com.it.zuiwen.ui.Ink.*;

final class RaidFind {
    static final String[] QUALITY={"普通","优秀","稀有","史诗","传说","神话","至宝"};
    static final Color[] COLOR={c(0xe0e5ef),c(0x8ee0b1),c(0x80c2ff),c(0xd4a4ff),c(0xffca58),c(0xff7379),c(0x88f3eb)};
    private static final String[] MARK={"白","绿","蓝","紫","金","红","彩"};
    private static final String[][] TITLES={
        {"旧王银币","霜纹铜章","煤晶碎块"},{"钟楼琉璃珠","青玉耳坠","夜光石"},
        {"暮钟怀表","霜镜香瓶","星砂瓶"},{"王室圣杯","冰晶玺印","龙血结晶"},
        {"钟王权杖","霜羽胸针","蚀月宝匣"},{"灰烬金冠","女皇的项链","永夜龙卵"},
        {"失落王座","霜镜之心","遗落神格"}
    };
    private static final int[][] SIZES={{1,1,1},{1,1,1},{2,1,2},{2,2,1},{3,1,4},{4,1,6},{6,4,3}};
    private static final int[][] VALUES={{60,75,50},{150,180,135},{360,295,410},{800,900,720},{1800,1450,2300},{4000,3450,5700},{9000,10800,12600}};
    static RaidItem treasure(int tier,int theme){
        var t=new RaidItem("treasure",MARK[tier]+" · "+TITLES[tier][theme],
            Raid.MAPS[theme]+"藏品",SIZES[tier][theme],VALUES[tier][theme]);
        t.code=tier*3+theme+1;
        return t;
    }
    static int tier(RaidItem i){
        if(i.relic())return RaidKit.TIER[i.code];
        if(i.kind.equals("relicSeal"))return 3;
        if(i.kind.equals("treasure"))for(int t=6;t>=0;t--)if(i.name.startsWith(MARK[t]))return t;
        if(i.card())return i.foil?6:RaidCards.grade(i.code);
        return i.value>=1200?3:i.value>=400?2:i.value>=100?1:0;
    }
    static String name(RaidItem i){
        return i.kind.equals("treasure")&&i.name.contains(" · ")?i.name.substring(i.name.indexOf(" · ")+3):i.label();
    }
    static String appraisal(RaidItem i){
        if(i.relic()&&!i.physical)return tier(i)>=3?"临时遗物 · 可封印带出":"临时遗物 · 仅本局生效";
        return i.value+" 金    ·    "+i.size+" 格    ·    "+i.value/i.size+" 金 / 格";
    }
    static Sound.Cue cue(int tier){
        return switch(tier){case 6->Sound.Cue.PRISM;case 5->Sound.Cue.MYTH;case 4->Sound.Cue.GILDED;default->Sound.Cue.DISCOVER;};
    }
}
