package com.it.zuiwen.ui;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Random;

/** 单账号的城镇与远征快照。只在出发和结算时转移仓库资产。 */
final class Raid implements Serializable {
    private static final long serialVersionUID = 1L;
    static final String[] JOBS={"战士","刺客","法师"};
    static final String[] MAPS={"暮钟之塔","霜镜王庭","永夜圣殿"};
    private static final int[] HEALTH={100,85,80};
    private static final String[] TALENTS={"每回合首次用牌获得护盾时，额外获得2点护盾",
        "每回合打出第3张牌后，抽1张牌","每回合首次打出至少2费的本职牌时，抽1张牌"};
    private static final String[] BOSSES={"钟王蓄力时，提前准备防御","霜镜期间持续伤害依然有效","聚能时打出两张直伤牌削弱吐息"};
    City city=new City();
    RaidKit kit=new RaidKit();
    long plannedRelics(){return vault.stream().filter(i->i.relic()&&!i.slot.isEmpty()).count();}
    boolean suffer(int amount){
        hp=Math.max(0,hp-amount);
        if(hp>0||kit.revive(this))return true;
        finish(false);return false;
    }
    int startingHealth(){return HEALTH[job]+city.bonusHp(map);}
    int forge(String kind){var item=worn(kind);return item==null?0:item.forge;}
    String talent(){return TALENTS[job];}
    private static final String DECK="牌组", BAG="背包", SAFE="保险箱", GEAR="装备";
    final ArrayList<RaidItem> deck=new ArrayList<>(),bag=new ArrayList<>(),safe=new ArrayList<>(),
            gear=new ArrayList<>(),vault=new ArrayList<>();
    final Random rng=new Random();
    final int[] xp=new int[3];
    long runId;
    int job,map,hp,maxHp,gold,bank,escapes,bossMask,carry;
    int starter=2,safeSize=1,bagSize=6;
    boolean active,wanderer;
    String note="常规远征可从收藏品和牌库选择行装，也可免费出发。";
    RaidRoute route;

    int[] codes() { return deck.stream().mapToInt(i->i.code).toArray(); }
    boolean equipped(String kind) { return worn(kind)!=null; }
    private RaidItem worn(String kind) {
        for (RaidItem i:gear) if(i.kind.equals(kind)) return i;
        return null;
    }
    int used(ArrayList<RaidItem> list) {
        return list.stream().mapToInt(i->i.size).sum();
    }
    String title(int j) {
        return xp[j]>=1000 ? "传奇" : xp[j]>=300 ? "精锐" : xp[j]>=100 ? "老兵" : "新兵";
    }
    static boolean upgradable(int code) { return RaidCards.upgradable(code); }

    private String mixError(int code, Iterable<RaidItem> selected, RaidItem removed) {
        int other=RaidCards.job(code);
        if(other<0 || other==job) return null;
        if(RaidCards.grade(code)==4) return "S 牌仅限主职业";
        ArrayList<String> foreign=new ArrayList<>();
        int current=-1;
        for(RaidItem i:selected) {
            if(i==removed) continue;
            int j=RaidCards.job(i.code);
            if(j>=0 && j!=job) {
                current=j;
                foreign.add(i.name);
            }
        }
        if(current>=0 && current!=other) return "换副职前移出 "+String.join("、",foreign);
        if(foreign.size()>=2) return "副职已满，替换 "+String.join(" 或 ",foreign);
        return null;
    }

    boolean canMix(int code) { return mixError(code,deck,null)==null; }
    boolean canEquip(int code) { return deck.size()<20 && canMix(code); }
    private int freeCount() { return (int)deck.stream().filter(c->!c.physical).count(); }

    int capacity() {
        int base=bossMask==7?4:bossMask!=0?3:escapes>=5?2:escapes>0?1:0;
        return new int[]{1,2,3,4,6}[Math.min(4,base+city.level(1))];
    }

    int planned(String slot) {
        int total=0;
        for(RaidItem i:vault) if(i.slot.equals(slot)) total+=i.size;
        return total;
    }
    int plannedBag() {
        if(wanderer) return 12;
        for(RaidItem i:vault) if(i.slot.equals(GEAR) && i.kind.equals("pack")) return i.code;
        return 6;
    }
    int fee() {
        return vault.stream().filter(i->i.insured).mapToInt(RaidItem::premium).sum();
    }
    int points() {
        return vault.stream().filter(i->!i.slot.isEmpty()).mapToInt(RaidItem::points).sum();
    }
    long plannedCards() {
        return vault.stream().filter(i->!i.slot.isEmpty() && i.card()).count();
    }

    private java.util.List<RaidItem> plannedDeck() {
        return vault.stream().filter(i->i.slot.equals(DECK)).toList();
    }

    private int value(boolean protectedOnly) {
        int amount=protectedOnly ? 0 : active ? gold : carry;
        if(active) {
            if(!protectedOnly)for(var i:kit.worn)if(i.physical)amount+=i.value;
            for(RaidItem i:safe) if(protectedOnly) amount+=i.value;
            for(RaidItem i:deck) if(!protectedOnly && i.physical) amount+=i.value;
            for(RaidItem i:bag) if(i.insured==protectedOnly) amount+=i.value;
            for(RaidItem i:gear) if(i.insured==protectedOnly) amount+=i.value;
        } else {
            for(RaidItem i:vault) if(!i.slot.isEmpty() && (i.slot.equals(SAFE)||i.insured)==protectedOnly)
                amount+=i.value;
        }
        return amount;
    }
    int risk() { return value(false); }
    int protectedValue() { return value(true); }

    String summary() {
        if(active) return "牌组 "+deck.size()+"/20 · 背包 "+used(bag)+"/"+bagSize+" · 箱 "+used(safe)+"/"+safeSize;
        return "实体牌 "+plannedCards()+"/3 · "+points()+"/5点 · 背包 "+planned(BAG)+"/"+plannedBag()
            +" · 箱 "+planned(SAFE)+"/"+(wanderer?1:capacity())+" · 保费 "+fee()+" · 风险 "+risk()+"金";
    }

    private String entryError() {
        if(active) return "远征尚未结束";
        if(java.util.Arrays.stream(starters()).noneMatch(c->c==starter)) return "请选择本职初始牌";
        if(carry<0 || carry>1000 || (wanderer && carry!=0)) return "带入金币超限";
        if(bank<carry+fee()) return "余额不足以支付保费和携带金币";
        if(plannedRelics()>2)return "实体遗物最多带入两件，含背包与保险箱";
        if(points()>5 || plannedCards()>3) return "实体卡最多 3 张、合计 5 点";
        if(planned(BAG)>plannedBag() || planned(SAFE)>capacity()) return "背包或保险箱空间不足";
        if(!RaidGrid.canPack(vault.stream().filter(i->i.slot.equals(BAG)).toList(),plannedBag())
                ||!RaidGrid.canPack(vault.stream().filter(i->i.slot.equals(SAFE)).toList(),capacity()))
            return "连续空间不足，请撤回部分物品";
        ArrayList<String> slots=new ArrayList<>();
        var selected=plannedDeck();
        for(RaidItem i:vault) {
            if(i.insured && (!i.equipment() || !i.slot.equals(GEAR))) return "仅穿戴的装备可投保";
            if(i.slot.isEmpty()) continue;
            if(wanderer || !i.physical) return "仅常规远征可携带仓库资产";
            switch(i.slot) {
                case "遗物" -> {
                    if(!i.relic()||slots.contains("遗物"+i.code))return "必须携带不同的激活遗物";
                    slots.add("遗物"+i.code);
                }
                case DECK -> {
                    if(!i.card()) return "仅可装入卡牌";
                    String error=mixError(i.code,selected,i);
                    if(error!=null) return error;
                }
                case SAFE -> { if(!i.protectable()) return "无法放入保险箱"; }
                case GEAR -> {
                    if(!i.wearable() || slots.contains(i.kind)) return "同一部位只能穿戴一件";
                    slots.add(i.kind);
                }
                case BAG -> {}
                default -> { return "无效的带入位置"; }
            }
        }
        return null;
    }

    void depart() {
        String error=entryError();
        if(error!=null) {note=error;return;}
        gold=carry+city.bonusGold(map);
        bank-=carry+fee();
        carry=0;
        safeSize=wanderer ? 1 : capacity();
        bagSize=plannedBag();
        hp=maxHp=startingHealth();
        for(int code:new int[]{0,0,0,1,1,1,starter}) {
            RaidItem i=new RaidItem(code,false);
            i.initial=true;
            deck.add(i);
        }
        var iter=vault.iterator();
        while(iter.hasNext()) {
            RaidItem i=iter.next();
            if(i.slot.isEmpty()) continue;
            if(i.insured)i.insuredCode=i.code;
            switch(i.slot) {
                case "遗物" -> kit.equip(this,i);
                case DECK -> deck.add(i);
                case GEAR -> gear.add(i);
                case SAFE -> safe.add(i);
                case BAG -> bag.add(i);
            }
            i.slot="";
            iter.remove();
        }
        runId++;
        active=true;
        note="按 K 选择开局遗物，按 P 使用探索牌。箱内物品受保护。";
        route=new RaidRoute(this);
    }

    void win(int earned) {
        if(!active) return;
        xp[job]+=earned;
        if(earned==60) bossMask|=1<<map;
    }

    void finish(boolean success) {
        if(!active) return;
        int before=vault.size(),lost=success ? 0 : risk();
        if(success) {
            bank+=gold;
            escapes++;
        }
        for(var list:java.util.List.of(deck,bag,safe,gear,kit.worn)) {
            for(RaidItem i:list) {
                if(i.physical && (success || list==safe || i.insured)) {
                    if(i.insured&&!success)i.code=i.insuredCode;
                    i.insuredCode=0;
                    i.insured=false;
                    vault.add(i);
                }
            }
            list.clear();
        }
        safeSize=capacity();
        note=(success ? "撤离成功 · 带回 "+gold+" 金" : "远征失败 · 损失 "+lost+" 金价值")
             +" · 归仓 "+(vault.size()-before)+" 件 · 保险箱 "+safeSize+" 格";
        bagSize=wanderer ? 12 : 6;
        kit=new RaidKit();
        active=false;
        gold=0;
        route=null;
    }

    void actions(ArrayList<RaidAction> out) {
        int start=out.size();
        if(!active){
            town(out);
            // 保留已有整备与仓库操作编号，扩展的开局选择附在末尾。
            int[] codes=starters();
            for(int n=3;n<codes.length;n++)starterChoice(out,codes[n]);
        }
        else if(route.inventoryAllowed()) inventory(out);
        guard(out,start);
    }

    // 即使延迟到开战、结算或下一局才收到点击，也不能执行旧的物品操作。
    private void guard(ArrayList<RaidAction> out,int start) {
        long run=runId;
        boolean inRaid=active;
        for(int ix=start;ix<out.size();ix++) {
            RaidAction a=out.get(ix);
            if(a.run()!=null) out.set(ix,new RaidAction(a.group(),a.label(),a.detail(),()->{
                if(run==runId && inRaid==active && (!active || route.inventoryAllowed())) a.run().run();
            },a.confirm(),a.item()));
        }
    }

    private void choose(ArrayList<RaidAction> out,String label,String detail,boolean selected,Runnable change) {
        out.add(new RaidAction("出征",(selected?"✓ ":"")+label,detail,selected?null:change));
    }

    private void clearPlan() {
        for(RaidItem i:vault) {
            i.slot="";
            i.insured=false;
        }
        carry=0;
    }

    private void town(ArrayList<RaidAction> out) {
        for(int j=0;j<3;j++) {
            int m=j;
            choose(out,MAPS[m],((bossMask & (1<<m))==0?"":"已通关 · ")+BOSSES[m],map==m,()->map=m);
        }
        for(int j=0;j<3;j++) {
            int k=j;
            choose(out,JOBS[k]+" · "+(HEALTH[k]+city.bonusHp(map))+"血",title(k)+" "+xp[k]+"经验 · "+TALENTS[k],
                    job==k,()->{job=k; starter=2+8*k;});
        }
        int[] codes=starters();
        for(int n=0;n<3;n++)starterChoice(out,codes[n]);
        choose(out,"常规远征","可带仓库资产 · 借用 6 格行囊 · 保险箱 "+capacity()+" 格",
            !wanderer,()->wanderer=false);
        choose(out,"流浪者远征","清空带入选择 · 免费借 12 格背包与 1 格箱",
            wanderer,()->{clearPlan();wanderer=true;});
        String error=entryError();
        out.add(new RaidAction("出征","确认出发",error!=null?error:
            MAPS[map]+" · "+JOBS[job]+" · "+RaidCards.name(starter)+" · 携带 "+carry+" 金 · 保费 "+fee()+" 金 · 阵亡损失 "+risk()+" 金",
            error!=null?null:this::depart,true));

        out.add(new RaidAction("整备","起手牌组","3 打击、3 防御、"+RaidCards.name(starter)+" · "+planned(DECK)+" 张自带牌",null));
        if(!wanderer) {
            out.add(new RaidAction("整备","带入金币 +100","携带 "+carry+"/1000 金 · 阵亡全部掉落",
                carry+100+fee()<=bank && carry<1000 ? ()->carry+=100 : null));
            out.add(new RaidAction("整备","带入金币 −100","仓库余额 "+bank+" 金 · 保费 "+fee()+" 金",
                carry>0 ? ()->carry-=100 : null));
            out.add(new RaidAction("整备","取消全部带入","清空带入选择和投保，物品仍在仓库",this::clearPlan));
        }

        int n=out.size();
        for(RaidItem i:vault) {
            if(i.slot.isEmpty()) continue;
            int first=out.size();
            out.add(new RaidAction("整备","撤回 "+i.label(),i.slot+" · "+i.info(),()->{i.insured=false;i.slot="";}));
            if(i.slot.equals(GEAR) && i.equipment()) {
                out.add(new RaidAction("整备",(i.insured?"退保 ":"投保 ")+i.name,
                    "保费 "+i.premium()+" 金 · 出发后不退 · 阵亡返还原件",()->i.insured=!i.insured));
            }
            RaidAction.bind(out,first,i);
        }
        if(n==out.size()) out.add(new RaidAction("整备","未选择物品",wanderer ?
            "流浪者不携带仓库资产" : "去仓库选取物品，穿戴装备后可在这里投保",null));
        if(vault.isEmpty()) {
            out.add(new RaidAction("仓库","仓库为空","免费出征，搜索物资后在第 5 层撤离",null));
            return;
        }
        int bagSpace=plannedBag()-planned(BAG), safeSpace=capacity()-planned(SAFE);
        int pts=points();
        long count=plannedCards();
        var selected=plannedDeck();
        var wearing=new ArrayList<String>();
        for(RaidItem i:vault) if(i.slot.equals(GEAR)) wearing.add(i.kind);
        for(RaidItem i:vault) {
            int first=out.size();
            if(!i.slot.isEmpty()) {
                out.add(new RaidAction("仓库","撤回 "+i.label(),i.slot+" · "+i.info(),()->{i.slot="";i.insured=false;},false,i));
                continue;
            }
            if(i.kind.equals("mystery")){
                out.add(new RaidAction("仓库","鉴定封印牌","预先确定的 B 至 S 级实体卡，也可直接出售",i::identify));
            } else if(wanderer) {
                out.add(new RaidAction("仓库",i.label(),"流浪者不可带入 · "+i.info(),null));
            } else if(i.card() && (count>=3 || pts+i.points()>5)) {
                out.add(new RaidAction("仓库",i.label(),"带入上限 3 张、5 点 · 此牌 "+i.points()+" 点",null));
            } else {
                if(i.relic()){
                    String full=plannedRelics()>=2?"已选满 2 件遗物":null;
                    boolean same=vault.stream().anyMatch(x->x.slot.equals("遗物")&&x.code==i.code);
                    stage(out,i,"遗物",full!=null?full:same?"已激活同名遗物":null);
                    stage(out,i,BAG,full!=null?full:i.size>bagSpace?"背包空间不足":null);
                    stage(out,i,SAFE,full!=null?full:i.size>safeSpace?"保险箱空间不足":null);
                }else{
                if(i.card()) stage(out,i,DECK,mixError(i.code,selected,null));
                if(i.wearable()) stage(out,i,GEAR,wearing.contains(i.kind)?"先撤回同部位装备":null);
                stage(out,i,BAG,i.size>bagSpace?"背包空间不足":null);
                if(i.protectable()) stage(out,i,SAFE,i.size>safeSpace?"保险箱空间不足":null);
                }
            }
            out.add(new RaidAction("出售","出售 "+i.label(),"回收 "+i.value+" 金 · "+i.effect(),
                ()->{if(vault.remove(i)) bank+=i.value;},true));
            RaidAction.bind(out,first,i);
        }
    }

    int[] starters(){return new int[]{2+8*job,6+8*job,26+job,33+8*job,37+8*job,57+job};}
    private void starterChoice(ArrayList<RaidAction> out,int skill){
        choose(out,RaidCards.name(skill),"初始 C · "+RaidCards.cost(skill)+"费 · "+RaidCards.desc(skill),starter==skill,()->starter=skill);
    }

    private void stage(ArrayList<RaidAction> out,RaidItem i,String slot,String error) {
        String prefix=switch(slot) {
            case "遗物" -> "激活 ";
            case DECK -> "入组 ";
            case GEAR -> "穿戴 ";
            case SAFE -> "入箱 ";
            default -> "装包 ";
        };
        String detail=error==null ? (i.card()?i.points()+"点 · ":"")+i.info() : error;
        out.add(new RaidAction("仓库",prefix+(i.relic()?i.name:i.label()),detail,error==null ? ()->{
            i.slot=slot;
            note="已选 "+i.name+" → "+slot+"。可在本局行装中查看或撤回。";
        } : null));
    }

    private void inventory(ArrayList<RaidAction> out) {
        out.add(new RaidAction("整理","自动整理","将大件优先放入连续空位",()->RaidGrid.arrange(this,true)));
        kit.actions(this,out);
        for(RaidItem i:deck) {
            if(i.physical) itemActions(out,DECK,deck,i);
            else {
                out.add(new RaidAction(DECK,i.label(),i.info(),null));
                if(!i.initial&&i.code!=29) sealAction(out,i);
            }
        }
        if(bag.isEmpty()) out.add(new RaidAction(BAG,"背包为空","普通物资可直接使用，阵亡会掉落",null));
        for(RaidItem i:bag) {
            switch(i.kind) {
                case "mystery" -> out.add(new RaidAction(BAG,"鉴定封印牌","揭晓 B 至 S 级实体牌，保留在背包内",i::identify));
                case "potion" -> out.add(new RaidAction(BAG,"使用 "+i.name,"恢复 15 生命 · 现有 "+hp+"/"+maxHp,
                    hp>=maxHp ? null : ()->{if(bag.remove(i)) hp=Math.min(maxHp,hp+15);}));
                case "exit" -> out.add(new RaidAction(BAG,"使用 "+i.name,route.abyss()?"深渊内禁止使用撤离卷轴":"立即撤离，未拾取物品将丢失",
                      route.abyss()?null:()->{if(bag.remove(i)) route.extract();},true));
                case "seal" -> out.add(new RaidAction(BAG,i.name,"在牌组中选择一张临时牌进行封印",null));
            }
            itemActions(out,BAG,bag,i);
        }
        if(safe.isEmpty()) out.add(new RaidAction(SAFE,"保险箱为空","箱内物品阵亡后归仓，取出后失去保护",null));
        for(RaidItem i:safe) itemActions(out,SAFE,safe,i);
        if(gear.isEmpty()) out.add(new RaidAction(GEAR,"借用行囊 "+bagSize+" 格","暂无装备，背包内的装备可以穿戴",null));
        for(RaidItem i:gear) itemActions(out,GEAR,gear,i);

        for(RaidItem a:safe) for(RaidItem b:bag) {
            if(!b.protectable() || used(safe)+b.size-a.size>safeSize || used(bag)+a.size-b.size>bagSize) continue;
            swap(out,safe,a,bag,b,"入箱 "+b.label(),"取出 "+a.label()+" 至背包");
        }
        for(RaidItem a:deck) {
            if(!a.physical) continue;
            for(var list:java.util.List.of(bag,safe)) {
                for(RaidItem b:list) {
                    if(!b.card() || mixError(b.code,deck,a)!=null) continue;
                    if(canEquip(b.code) && used(list)<(list==safe?safeSize:bagSize)) continue;
                    swap(out,deck,a,list,b,"入组 "+b.label(),"将 "+a.label()+" 放入"+(list==safe?SAFE:BAG));
                }
            }
        }
    }

    private void swap(ArrayList<RaidAction> out,ArrayList<RaidItem> left,RaidItem a,
                      ArrayList<RaidItem> right,RaidItem b,String label,String detail) {
        out.add(new RaidAction("对调",label,detail,()->{
            int x=left.indexOf(a),y=right.indexOf(b);
            if(x>=0 && y>=0) {
                left.set(x,b);
                right.set(y,a);
            }
        }));
    }

    private void sealAction(ArrayList<RaidAction> out,RaidItem i) {
        RaidItem lowest=null;
        for(RaidItem scroll:bag) {
            if(scroll.kind.equals("seal") && scroll.code>=RaidCards.grade(i.code)
                    && (lowest==null || scroll.code<lowest.code)) lowest=scroll;
        }
        RaidItem seal=lowest;
        String error=freeCount()<=5 ? "至少保留 5 张初始或临时牌"
                : seal==null ? "背包需要同级或更高的卷轴" : null;
        out.add(new RaidAction(DECK,"封印 "+i.label(),error!=null ? error :
            "消耗 "+seal.name+" · 变为实体牌，留在组内阵亡会掉落",error!=null ? null : ()->{
                if(!i.physical && freeCount()>5 && bag.remove(seal)) i.physical=true;
            },true));
    }

    void takeActions(ArrayList<RaidAction> out,ArrayList<RaidItem> loot) {
        if(!active || !route.inventoryAllowed()) return;
        int start=out.size();
        for(RaidItem i:loot) {
            int first=out.size();
            itemActions(out,"探索",loot,i);
            RaidAction.bind(out,first,i);
        }
        guard(out,start);
    }
    void takeOne(ArrayList<RaidAction> out,ArrayList<RaidItem> loot,RaidItem item){
        if(!active||!route.inventoryAllowed()||!loot.contains(item))return;
        int start=out.size();
        itemActions(out,"探索",loot,item);
        guard(out,start);
    }
    void detailActions(ArrayList<RaidAction> out,long id){
        for(var source:java.util.List.of(bag,safe))for(var item:source)if(item.id==id){
            int first=out.size();
            if(source==bag)switch(item.kind){
                case "mystery" -> out.add(new RaidAction("整理","鉴定封印牌",item.desc,item::identify));
                case "potion" -> out.add(new RaidAction("整理","使用秘药",hp>=maxHp?"生命值已满":"恢复15点生命",hp>=maxHp?null:()->{
                    if(bag.remove(item))hp=Math.min(maxHp,hp+15);
                }));
                case "exit" -> out.add(new RaidAction("整理","使用撤离卷轴",route.abyss()?"深渊中无法撤离":"立即撤离，未拾取物品将丢失",
                    route.abyss()?null:()->{if(bag.remove(item))route.extract();},true));
            }
            itemActions(out,"整理",source,item);
            guard(out,first);
            return;
        }
    }

    private void itemActions(ArrayList<RaidAction> out,String group,ArrayList<RaidItem> from,RaidItem i) {
        if(i.relic()&&from!=safe){
            kit.activate(this,out,group,from,i);
            if(!i.physical)return;
        }
        if(i.card() && from!=deck) {
            String error=deck.size()>=20 ? "牌组已满，先移出实体牌" : mixError(i.code,deck,null);
            move(out,group,"入组 ",i,from,deck,error);
        }
        if(from!=bag) {
            int cap=from==gear && i.kind.equals("pack") ? kit.capacity(wanderer?12:6) : bagSize;
            move(out,group,from==gear?"卸下 ":"装包 ",i,from,bag,
                used(bag)+i.size>cap ? "背包空间不足，需要 "+i.size+" 格，容量 "+cap :
                RaidGrid.fits(bag,cap,i)?null:"无法容纳这件物品的形状");
        }
        if(from!=safe && i.protectable()) {
            move(out,group,"入箱 ",i,from,safe,RaidGrid.fits(safe,safeSize,i)?null:"保险箱空间不足");
        }
        if(i.wearable() && from!=gear) {
            RaidItem old=worn(i.kind);
            int cap=i.kind.equals("pack") ? kit.capacity(i.code) : bagSize;
            int required=used(bag)-(from==bag ? i.size : 0)+(old==null ? 0 : old.size);
            String info=old==null ? i.info() : "换下 "+old.name+" 放入背包 · "+i.desc;
            out.add(new RaidAction(group,"穿戴 "+i.name,required>cap ? "换装后背包空间不足" : info,
                required>cap ? null : ()->{
                    if(!from.remove(i)) return;
                    if(old!=null && gear.remove(old)) bag.add(old);
                    gear.add(i);
                    bagSize=cap;
                }));
        }
        if((from==bag || from==safe || from==deck) && !i.insured)
            out.add(new RaidAction(group,"丢弃 "+i.label(),"永久丢失 · "+i.info(),
                ()->from.remove(i),i.card() || i.relic() || i.kind.equals("relicSeal") || i.kind.equals("treasure")));
    }

    private void move(ArrayList<RaidAction> out,String group,String verb,RaidItem i,
                      ArrayList<RaidItem> from,ArrayList<RaidItem> to,String error) {
        String protection=to==safe ? "阵亡保留 · " : i.insured ? "" : "阵亡掉落 · ";
        out.add(new RaidAction(group,verb+i.label(),error!=null ? error : protection+i.info(),
            error!=null ? null : ()->{
                if(!from.remove(i)) return;
                i.cell=0;
                to.add(i);
                if(from==gear && i.kind.equals("pack")) bagSize=kit.capacity(wanderer?12:6);
            }));
    }

    void upgradeActions(ArrayList<RaidAction> out,Runnable after) {
        if(!active || !route.inventoryAllowed()) return;
        int start=out.size();
        for(RaidItem i:deck) {
            if(!upgradable(i.code)) continue;
            out.add(new RaidAction("探索","强化 "+i.label(),(i.physical?"实体":"本局")+" · "+RaidCards.desc(i.code+100),
                ()->{if(deck.contains(i) && upgradable(i.code)) {i.upgrade();after.run();}}));
        }
        guard(out,start);
    }

    void deleteActions(ArrayList<RaidAction> out,Runnable after) {
        if(!active || !route.inventoryAllowed() || freeCount()<=5) return;
        int start=out.size();
        for(RaidItem i:deck) {
            if(i.physical) continue;
            out.add(new RaidAction("探索","删除 "+i.label(),i.info(),()->{
                if(!i.physical && freeCount()>5 && deck.remove(i)) after.run();
            },true));
        }
        guard(out,start);
    }
}
