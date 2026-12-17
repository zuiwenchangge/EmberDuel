package com.it.zuiwen.ui;

import java.io.Serializable;
import java.util.*;

/** 只保存本局的遗物槽和探索牌。实体遗物随物品实例在各容器之间转移。 */
final class RaidKit implements Serializable {
    private static final long serialVersionUID=1L;
    static final String[] NAMES={"幸运银币","嗜血獠牙","贪婪魔戒","剧毒核心","不死鸟之羽","镜像水晶","深渊契约","命运之轮"};
    static final int[] TIER={2,3,3,4,4,5,5,6};
    static final String[] EFFECT={
        "每次搜索有 10% 概率多得一件藏品",
        "每次战斗获胜后恢复 5 点生命",
        "每携带 1000 金，开战获得 2 盾，最多 10 盾",
        "中毒上限提高至 30 层",
        "每局首次受到致命伤害时恢复 30% 生命",
        "每回合免费重复首张非基础、非能力的 1 费伤害或护盾牌",
        "直接伤害提高 40%，生命上限降低 25%，卸下不回血",
        "每战随机获得 12 盾、2 能量或恢复 12 生命"};
    static final String[] SKILLS={"洞察","疾行","寻宝","隐匿","空间扩展","时光回溯","空间传送"};
    static final String[] GRADE={"C","C","B","B","A","A","S"};
    static final String[] HELP={"揭开最近的两个未知地点","下一次相邻移动不消耗回合","标记物资总值最高的地点",
        "接下来两回合，掠夺者不再主动靠近你","本局背包容量提高一级，最多 30 格","回退 3 个区域回合，不恢复已拿物资，每局一次","免费传送到已到访的地点，每局一次"};
    final ArrayList<RaidItem> worn=new ArrayList<>();
    final int[] charges={1,1,1,0,0,0,0};
    boolean chosen,spent,expanded,rewound,warped,iceUsed;
    long iceId;
    final Random random=new Random();
    int clock=-1;

    static RaidItem stone(){return new RaidItem("relicSeal","遗物封印石","在遗物页消耗一枚，将紫色及以上遗物变为实体",1,250);}
    static RaidItem relic(int id){
        var i=new RaidItem("relic",NAMES[id],EFFECT[id],1,new int[]{0,0,0,600,1200,2400,4800}[TIER[id]]);
        i.code=id;i.physical=false;return i;
    }
    static RaidItem roll(Random rng,int stage){
        int chance=rng.nextInt(100)+stage*3;
        int id=chance>=99?7:chance>=86?5+rng.nextInt(2):chance>=61?3+rng.nextInt(2):rng.nextInt(3);
        return relic(id);
    }
    String bookshelf(){
        int k=random.nextInt(5);
        charges[k]++;
        return "获得探索牌「"+SKILLS[k]+"」";
    }
    int mask(){
        int bits=0;
        for(var i:worn)bits|=1<<i.code;
        return bits;
    }
    boolean has(int id){return (mask()&(1<<id))!=0;}
    String error(RaidItem i){
        if(has(i.code))return "同名效果不可叠加";
        if(worn.size()>=6)return "遗物槽已满，请先卸下或放弃";
        return null;
    }
    void equip(Raid r,RaidItem i){
        if(!i.relic()||error(i)!=null)throw new IllegalStateException("无法激活遗物");
        worn.add(i);
        if(i.code==6){r.maxHp=r.startingHealth()*3/4;r.hp=Math.min(r.hp,r.maxHp);}
    }
    private void remove(Raid r,RaidItem i){
        if(worn.remove(i)&&i.code==6)r.maxHp=r.startingHealth();
    }
    boolean revive(Raid r){
        if(!has(4)||spent||r.hp>0)return false;
        spent=true;r.hp=Math.max(1,r.maxHp*3/10);r.note="不死鸟之羽已触发，本局无法再次复活";
        return true;
    }
    int capacity(int base){
        if(!expanded)return base;
        return switch(base){case 6->12;case 12->16;case 16->20;case 20->25;default->30;};
    }
    int[] combatDeck(Raid r){
        if(iceId==0)return r.codes();
        int[] result=r.deck.stream().filter(i->i.id!=iceId).mapToInt(i->i.code).toArray();
        iceId=0;return result;
    }
    void prepare(Raid r,RaidFight f){
        f.relics=mask();
        if(has(2))f.shield+=Math.min(10,r.gold/1000*2);
        if(has(7)){
            f.blessing=1+r.rng.nextInt(3);
            switch(f.blessing){
                case 1->f.shield+=12;
                case 2->f.energy+=2;
                case 3->{r.hp=Math.min(r.maxHp,r.hp+12);f.hp=r.hp;}
            }
        }
    }
    void activate(Raid r,ArrayList<RaidAction> out,String group,ArrayList<RaidItem> from,RaidItem i){
        String block=error(i);
        out.add(new RaidAction(group,"激活 "+i.name,block!=null?block:i.effect()+" · 占一个遗物槽",
            block!=null?null:()->{if(from.remove(i))equip(r,i);},i.code==6,i));
    }
    private void store(Raid r,ArrayList<RaidAction> out,RaidItem item,boolean safe){
        var dest=safe?r.safe:r.bag;
        boolean room=RaidGrid.fits(dest,safe?r.safeSize:r.bagSize,item);
        out.add(new RaidAction("遗物",(safe?"入箱 ":"卸下 ")+item.name,
            !room?"空间不足":safe?"暂停效果，阵亡保留":"放入背包，暂停效果，阵亡丢失",
            !room?null:()->{remove(r,item);item.cell=0;dest.add(item);},false,item));
    }
    void actions(Raid r,ArrayList<RaidAction> out){
        if(clock>=0&&!r.route.abyss())out.add(new RaidAction("遗物","紧急撤离","放弃本局全部金币，携带物品安全撤离。未拾取的物品会丢失。",
            ()->{r.gold=0;r.route.extract();},true));
        if(!chosen)for(int n=0;n<3;n++){
            var i=relic(n);String block=error(i);
            out.add(new RaidAction("遗物","选择 "+i.name,block!=null?block:"免费三选一 · "+i.effect(),
                block!=null?null:()->{if(!chosen){chosen=true;equip(r,i);}},true,i));
        }
        var seal=r.bag.stream().filter(i->i.kind.equals("relicSeal")).findFirst().orElse(null);
        for(var i:worn){
            String type=i.physical?"实体":TIER[i.code]<3?"不可封印":"临时";
            out.add(new RaidAction("遗物",type+" · "+i.name,i.code==4&&spent?"本局复活已消耗":i.effect(),null,false,i));
            if(i.physical){store(r,out,i,true);store(r,out,i,false);}
            else{
                if(TIER[i.code]>=3)out.add(new RaidAction("遗物","封印 "+i.name,seal==null?"背包需要遗物封印石":
                    "消耗 1 枚封印石，成功撤离归仓。放入保险箱才可在阵亡时保留。",
                    seal==null?null:()->{if(r.bag.remove(seal))i.physical=true;},true,i));
                out.add(new RaidAction("遗物","放弃 "+i.name,"永久失去本件临时遗物，腾出一个位置",()->remove(r,i),true,i));
            }
        }
        for(var i:r.bag)if(i.relic())activate(r,out,"遗物",r.bag,i);
        if(chosen&&worn.isEmpty())out.add(new RaidAction("遗物","空遗物槽","区域教堂、金库、精英、商店和物资柜均可能出现遗物",null));
        cards(r,out);
    }
    private void cards(Raid r,ArrayList<RaidAction> out){
        var z=r.route.zone;
        for(int n=0;n<7;n++){
            int k=n;
            String reason=charges[k]<=0?"暂无次数":z==null&&k!=4?"仅在区域内可用":null;
            if(reason==null)reason=switch(k){
                case 0->Integer.bitCount(z.known)>=z.count()?"所有地点已揭开":null;
                case 1->z.haste?"疾行已就绪":null;
                case 2->z.bestSite()<0?"已无可搜物资":null;
                case 3->z.stealth>0?"隐匿仍有效":null;
                case 4->expanded||r.bagSize>=30?"已扩展或达到上限":null;
                case 5->rewound?"本局已回溯":z.turn<3?"至少经过 3 回合":null;
                case 6->warped?"本局已传送":Integer.bitCount(z.visited)<2?"先探索其他地点":null;
                default->null;
            };
            String name=GRADE[k]+" · "+SKILLS[k]+" × "+charges[k];
            if(k==6&&reason==null){
                for(int i=0;i<z.count();i++)if(i!=z.pos&&z.visited(i)){
                    int target=i;
                    out.add(new RaidAction("探索牌","S · 传送至 "+(i+1)+" 号 "+RaidZone.SITES[z.sites[i]],HELP[6],
                        ()->{charges[k]--;warped=true;z.pos=target;},true));
                }
            }else out.add(new RaidAction("探索牌",name,(reason==null?"":reason+" · ")+HELP[k],
                reason!=null?null:()->{
                    charges[k]--;
                    switch(k){
                        case 0->z.discover();
                        case 1->z.haste=true;
                        case 2->{z.treasure=z.bestSite();z.known|=1<<z.treasure;}
                        case 3->z.stealth=2;
                        case 4->{expanded=true;r.bagSize=capacity(r.bagSize);}
                        case 5->{rewound=true;z.turn-=3;}
                    }
                    r.note=SKILLS[k]+"已生效，按 I 返回";
                },true));
        }
        var ice=r.deck.stream().filter(i->i.code%100==23).findFirst().orElse(null);
        if(ice!=null||iceUsed)out.add(new RaidAction("探索牌","冰封 · 暂停侵蚀",iceUsed?"本局已使用":z==null?"仅在区域内可用":
            "阻止接下来 3 个区域回合的侵蚀。下一场战斗少一张冰封，每局一次。",
            z==null||iceUsed?null:()->{iceUsed=true;iceId=ice.id;z.stasis=3;},true));
    }
}
