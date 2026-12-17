package com.it.zuiwen.ui;

import java.io.*;
import static com.it.zuiwen.ui.Loadout.Style;
import static com.it.zuiwen.ui.Loadout.Style.*;

/** 每种流派只有一种敌方印记。不可变状态用于卡牌预览与真实行动，两者共享结算规则。 */
record Effects(int rounds,int layers,int vigor,int shield,boolean frozen){
    static final Effects NONE=new Effects(0,0,0,0,false);

    // rounds 和 vigor 包括当前回合。仅增强下一次行动的效果从下回合开始计数。
    Effects action(Style style,int card){
        boolean strike=card==1,heal=card==2;
        if(!strike&&!heal){
            return style==SHADE&&card==0?NONE:this;
        }
        return switch(style){
            case BASE -> NONE;
            case SUNDER -> new Effects(strike?3:rounds,0,heal?3:vigor,0,false);
            case BULWARK -> new Effects(0,0,vigor,strike?12:24,false);
            case TOXIN -> new Effects(3,Math.min(3,layers+1),0,0,false);
            case SHADE -> strike&&rounds>0?NONE:new Effects(3,0,0,0,false);
            case BLAZE -> new Effects(2,0,0,0,false);
            case RIME -> new Effects(strike?2:0,0,0,0,heal&&rounds>0);
        };
    }
    Effects afterBlock(){
        return new Effects(0,0,2,shield,false);
    }
    Effects endRound(){
        if(rounds<=1&&vigor<=1)return NONE;
        return new Effects(Math.max(0,rounds-1),rounds>1?layers:0,Math.max(0,vigor-1),0,false);
    }
    int tick(Style style){
        if(rounds==0)return 0;
        return style==TOXIN?6*layers:style==BLAZE?12:0;
    }
    int incoming(Style style,int hit,boolean boss){
        if(frozen)return boss?hit*4/10:0;
        if(style==RIME&&rounds>0)hit=hit*7/10;
        return Math.max(0,hit-shield);
    }
    String label(Style style,boolean boss){
        if(frozen)return boss?"冰封 · 减伤 60%":"冻结 · 跳过行动";
        if(shield>0)return "护盾 "+shield+" · 本回合";
        String mark=rounds==0?"":switch(style){
            case SUNDER -> "破甲 +30%";
            case TOXIN -> "中毒 ×"+layers+"  −"+6*layers;
            case SHADE -> "影印";
            case BLAZE -> "灼烧 −12";
            case RIME -> "寒冷 −30%";
            default -> "";
        };
        if(!mark.isEmpty())mark+=" · "+rounds+" 回合";
        if(vigor>0)mark+=(mark.isEmpty()?"":"    ")+"战意 +8 · "+vigor+" 回合";
        return mark;
    }
    void write(DataOutput out)throws IOException{
        out.writeByte(rounds);out.writeByte(layers);out.writeByte(vigor);
        out.writeByte(shield);out.writeBoolean(frozen);
    }
    static Effects read(DataInput in,Style style)throws IOException{
        int r=SaveGame.range(in.readByte(),0,3),p=SaveGame.range(in.readByte(),0,3);
        int v=SaveGame.range(in.readByte(),0,3),s=SaveGame.range(in.readByte(),0,24);
        boolean f=in.readBoolean();
        if((p>0)!=(style==TOXIN&&r>0)||v>0&&style!=SUNDER&&style!=BULWARK
                ||s>0&&(style!=BULWARK||s!=12&&s!=24)||f&&(style!=RIME||r!=0)
                ||r>0&&(style==BASE||style==BULWARK))throw new IOException("战斗状态无效");
        return new Effects(r,p,v,s,f);
    }
}
