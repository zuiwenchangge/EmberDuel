package com.it.zuiwen.ui;

import java.io.Serializable;
import java.util.*;

/** 每个账号单独拥有的主城，和仓库使用同一次版本校验与写入。 */
final class City implements Serializable {
    private static final long serialVersionUID=1L;
    static final String[] TABS={"收藏馆","主城建设","委托板","工坊","交易所","珍藏库"};
    static final String[][] SECTIONS={Raid.MAPS,{"建筑总览"},Raid.MAPS,
        {"装备锻造","卡牌强化","三卡合成"},{"买入","出售"},{"存入","取出"}};
    static final String[] BUILD={"仓库","保险库","铁匠铺","卡牌工坊","交易所","收藏馆","医疗室"};
    static final String[] TITLE={"暮钟守望者","霜镜执政官","永夜引路人"};
    static final String[] BOSS={"无声钟王","镜后女皇","噬星古龙"};
    static final String[] BONUS={"出发时获得 10 金","篝火多恢复 2 点生命","搜索耗时减少 5%","初始生命上限 +3",
        "远征商店商品便宜 3%","每局首次超额搜索免除 5 威胁","第 5 层营地开启专属回响事件"};
    static final String[] EFFECT={"独立珍藏库增加 12 个位置，存入后不会误售或提交",
        "常规远征的保险箱扩充一级，最多 6 格","解锁装备锻造，提升可锻造等级",
        "解锁卡牌强化与合成，二级可强化至 +3、合成 A 牌",
        "增加交易所商品，并降低主城买入价 5%","每张地图的白色展品额外提供 10 初始金币","所有职业初始生命上限 +3"};
    private final int[] levels=new int[7];
    private final ArrayList<RaidItem> reserve=new ArrayList<>();
    private int displays;
    int delivered;
    int level(int i){return levels[i];}
    int total(){return Integer.bitCount(displays);}
    boolean has(int tier,int map){return (displays&(1<<(tier*3+map)))!=0;}
    int count(int map){
        int n=0;
        for(int t=0;t<7;t++)if(has(t,map))n++;
        return n;
    }
    boolean complete(int map){return count(map)==7;}
    int bonusHp(int map){return levels[6]*3+(has(3,map)?3:0);}
    int bonusGold(int map){return has(0,map)?10*(1+levels[5]):0;}
    int slots(){return 12*levels[0];}
    int stored(){return reserve.size();}
    record Row(String name,String sub,String detail,String action,String blocked,RaidItem item,Runnable run){}
    private static String unavailable(Raid r,int price){
        if(r.active)return "远征结束后可操作";
        return r.bank-r.carry-r.fee()<price?"可用金币不足":null;
    }
    private static void row(List<Row> rows,String name,String sub,String detail,String action,String blocked,RaidItem item,Runnable run){
        rows.add(new Row(name,sub,detail,action,blocked,item,blocked==null?run:null));
    }
    List<Row> rows(Raid r,int tab,int section){
        var list=new ArrayList<Row>();
        switch(tab){
            case 0 -> gallery(r,list,section);
            case 1 -> buildings(r,list);
            case 2 -> orders(r,list,section);
            case 3 -> workshop(r,list,section);
            case 4 -> market(r,list,section);
            case 5 -> storage(r,list,section);
        }
        return list;
    }
    private static RaidItem find(Raid r,int tier,int map,List<RaidItem> ignore){
        for(var i:r.vault)if(i.kind.equals("treasure")&&i.code==tier*3+map+1&&i.slot.isEmpty()&&!ignore.contains(i))return i;
        return null;
    }
    private void gallery(Raid r,List<Row> out,int m){
        for(int t=0;t<7;t++){
            var art=RaidFind.treasure(t,m);
            var item=find(r,t,m,List.of());
            boolean shown=has(t,m);
            String status=shown?"已陈列":item!=null?"可陈列":"未入藏";
            String block=shown?"已永久陈列":item==null?"需要一件未整备的同名藏品":unavailable(r,0);
            row(out,RaidFind.name(art),status,Raid.MAPS[m]+"专属加成 · "+BONUS[t]+"。永久陈列会消耗一件藏品，无法取回或出售。",
                "永久陈列",block,art,()->{if(r.vault.remove(item))displays|=1<<(art.code-1);});
        }
    }
    private void buildings(Raid r,List<Row> out){
        for(int i=0;i<7;i++){
            int b=i,lv=levels[b],price=(lv+1)*new int[]{300,1500,450,600,400,300,900}[i];
            int tier=lv+(b==1||b==6?1:0),map=b%3;
            var material=find(r,tier,map,List.of());
            var art=RaidFind.treasure(tier,map);
            String cost=lv==2?"已达最高等级":price+" 金 + "+RaidFind.name(art)+" × 1";
            String block=lv==2?"已满级":material==null?"缺少 "+RaidFind.name(art):unavailable(r,price);
            row(out,BUILD[b],"等级 "+lv+" / 2",EFFECT[b]+"。"+(lv<2?"本次需要 "+cost+"。材料来源为"+Raid.MAPS[map]+"。":cost),
                lv==0?"建设":"升级",block,lv==2?null:art,()->{
                    r.bank-=price;r.vault.remove(material);levels[b]++;
                    r.safeSize=r.capacity();
                });
        }
    }
    private void orders(Raid r,List<Row> out,int m){
        int[][] needs={{0,1},{2,2,3},{1,2},{3,4}};
        String[] titles={"领航员 · 旧路标","商人 · 失落珍玩","药师 · 新配方","王室 · 悬赏令"};
        String[] rewards={"350 金","随机 A 级实体牌","随机 B 级实体牌","随机 S 级实体牌"};
        for(int k=0;k<needs.length;k++){
            int id=k;
            var pay=new ArrayList<RaidItem>();
            var names=new StringJoiner("、");
            for(int tier:needs[id]){
                var found=find(r,tier,m,pay);
                names.add(RaidFind.name(RaidFind.treasure(tier,m)));
                if(found!=null)pay.add(found);
            }
            String block=pay.size()!=needs[id].length?"材料不足":unavailable(r,0);
            row(out,titles[id],pay.size()+" / "+needs[id].length+" 件","交付 "+names+"。领取 "+rewards[id]+"。委托可重复完成。",
                "交付委托",block,RaidFind.treasure(needs[id][0],m),()->{
                    r.vault.removeAll(pay);delivered++;
                    if(id==0)r.bank+=350;
                    else r.vault.add(new RaidItem(Forms.randomLine(r.rng)+(id==1?2:id==2?1:3),true));
                });
        }
    }
    private void workshop(Raid r,List<Row> out,int mode){
        int lv=levels[mode==0?2:3];
        Set<Integer> seen=new HashSet<>();
        for(var item:r.vault){
            if(!item.slot.isEmpty())continue;
            if(mode==0&&item.equipment()){
                int price=250*(item.forge+1);
                String block=lv==0?"请先建设铁匠铺":item.forge>=lv?"已达当前锻造上限":unavailable(r,price);
                row(out,item.name,"锻造 "+item.forge+" / "+lv,item.desc+"。每级增加 "+item.forgeBonus()+"。本次消耗 "+price+" 金。",
                    "锻造装备",block,item,()->{r.bank-=price;item.refine();});
            }else if(mode==1&&item.card()&&Raid.upgradable(item.code)){
                int price=(item.code/100+1)*300;
                String block=lv==0?"请先建设卡牌工坊":lv==1&&item.code>=100?"需要二级卡牌工坊":unavailable(r,price);
                row(out,item.label(),price+" 金","消耗 "+price+" 金。强化后"+RaidCards.desc(item.code+100)+"。保留闪卡状态。",
                    "强化卡牌",block,item,()->{r.bank-=price;item.upgrade();});
            }else if(mode==2&&item.card()&&!item.foil&&Forms.series(item.code)&&RaidCards.grade(item.code)<=2&&seen.add(item.code)){
                var pay=r.vault.stream().filter(i->i.card()&&i.code==item.code&&!i.foil&&i.slot.isEmpty()).limit(3).toList();
                int grade=RaidCards.grade(item.code),price=grade*250;
                String block=lv<grade?"需要 "+grade+" 级卡牌工坊":pay.size()<3?"同名原版牌不足":unavailable(r,price);
                row(out,item.label(),pay.size()+" / 3 张","消耗三张未强化的同名普通版实体牌和 "+price+" 金，合成 "+RaidCards.name(item.code+1)+"。"+RaidCards.desc(item.code+1),
                    "合成卡牌",block,item,()->{r.bank-=price;r.vault.removeAll(pay);r.vault.add(new RaidItem(item.code+1,true));});
            }
        }
    }
    private void market(Raid r,List<Row> out,int mode){
        if(mode==1){
            for(var i:r.vault)if(i.slot.isEmpty()){
                row(out,i.label(),i.value+" 金",i.effect()+"。出售获得 "+i.value+" 金，无法找回。","出售",unavailable(r,0),i,
                    ()->{if(r.vault.remove(i))r.bank+=i.value;});
            }
            return;
        }
        RaidItem[] wares={new RaidItem("sword","余烬短剑","首击伤害 +2",2,350),
            new RaidItem("armor","守夜甲","开战获得 4 盾",2,300),new RaidItem("charm","火种坠饰","篝火额外回复 5 生命",2,200),
            new RaidItem(2,true),new RaidItem(10,true),new RaidItem(18,true),
            new RaidItem(6,true),new RaidItem(14,true),new RaidItem(22,true),
            new RaidItem(3,true),new RaidItem(11,true),new RaidItem(19,true),
            new RaidItem(33,true),new RaidItem(41,true),new RaidItem(49,true),
            new RaidItem(37,true),new RaidItem(45,true),new RaidItem(53,true),
            new RaidItem(34,true),new RaidItem(42,true),new RaidItem(50,true),
            new RaidItem(38,true),new RaidItem(46,true),new RaidItem(54,true)};
        for(int j=0;j<wares.length;j++){
            var i=wares[j];int need=j<12?Math.max(0,j/3-1):RaidCards.grade(i.code);
            int price=i.value*(100-5*levels[4])/50;
            row(out,i.label(),price+" 金",i.effect()+"。支付 "+price+" 金，物品直接入库。",
                "买入",levels[4]<need?"需要 "+need+" 级交易所":unavailable(r,price),i,()->{r.bank-=price;r.vault.add(i);});
        }
    }
    private void storage(Raid r,List<Row> out,int mode){
        var from=mode==0?r.vault:reserve;
        var to=mode==0?reserve:r.vault;
        for(var i:from)if(i.slot.isEmpty()){
            String block=mode==0&&stored()>=slots()?(slots()==0?"请先建设仓库":"珍藏库已满"):unavailable(r,0);
            row(out,i.label(),i.value+" 金",i.effect()+"。珍藏库内的物品无法出售、出征或用于建设，取出后恢复正常。",
                mode==0?"存入":"取出",block,i,()->{if(from.remove(i))to.add(i);});
        }
    }
}
