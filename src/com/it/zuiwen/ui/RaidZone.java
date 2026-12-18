package com.it.zuiwen.ui;

import java.io.Serializable;
import java.util.*;

/** 一段主路只能访问一次。每件物品只存在于地点、行囊和待拾取列表中的一处。 */
final class RaidZone implements Serializable {
    private static final long serialVersionUID=1L;
    static final String[][] NAMES={{"城外废墟","王城内区","钟塔禁区","逆钟深渊"},
        {"覆雪村落","镜湖长街","王庭内苑","碎镜深渊"},{"暮色荒原","祭礼古道","永夜祭坛","蚀月深渊"}};
    static final String[] SITES={"驿站","藏书楼","药房","旧仓库","教堂","贵族宅邸","黑市","王室金库","地下通道"};
    static final String[] EVENTS={"黄金潮汐","晨雾","商队来访"};
    static final String[] DETAILS={"藏品品质提高一级","侦察会揭开更大范围","交易价格降低三成"};
    final int stage,cols,rows,event;
    final String name;
    final int[] sites;
    final ArrayList<ArrayList<RaidItem>> stock=new ArrayList<>(),left=new ArrayList<>();
    final ArrayList<Rival> rivals=new ArrayList<>();
    final ArrayList<String> log=new ArrayList<>();
    final Random rng;
    int turn,pos,known,visited;
    int treasure=-1,stealth,stasis;
    boolean haste;
    int bestSite(){
        int target=-1,best=-1;
        for(int i=0;i<count();i++){
            if(remaining(i)==0)continue;
            int value=0;
            for(var item:stock.get(i))value+=item.value;
            for(var item:left.get(i))value+=item.value;
            if(value>best){target=i;best=value;}
        }
        return target;
    }
    void discover(){
        for(int n=0;n<2;n++){
            int near=-1;
            for(int i=0;i<count();i++)if(!seen(i)&&(near<0||distance(pos,i)<distance(pos,near)))near=i;
            if(near>=0)known|=1<<near;
        }
    }
    Rival duelist;
    RaidZone(RaidRoute m){
        stage=m.floor/5;
        cols=stage==0?3:4;rows=stage>=2?4:3;
        rng=new Random(m.r.rng.nextLong());
        name=NAMES[m.r.map][stage];event=rng.nextInt(3);
        sites=new int[count()];
        var pool=new ArrayList<Integer>();
        for(int i=1;i<count()-1;i++)pool.add(1+(i-1)%7);
        Collections.shuffle(pool,rng);
        for(int i=0;i<count();i++){
            int type=sites[i]=i==0?0:i==count()-1?8:pool.get(i-1);
            var items=new ArrayList<RaidItem>();
            stock.add(items);left.add(new ArrayList<>());
            if(type==0||type==8)continue;
            for(int j=0;j<(type==7?3:2);j++){
                if(type==1||type==6&&j==0)items.add(new RaidItem(Forms.randomLine(rng)+rng.nextInt(2+Math.min(1,stage)),true));
                else if((type==2||type==4)&&j==0)items.add(new RaidItem("potion","秘药","恢复 15 生命",1,150));
                else if(type==3&&j==0)items.add(new RaidItem("key","宝库钥匙","可打开一处锁门",1,200));
                else{
                    int tier=type==7?2:type==5?1:0;
                    if(event==0)tier++;
                    while(tier<6&&rng.nextInt(100)<31+7*stage)tier++;
                    items.add(RaidFind.treasure(tier,m.r.map));
                }
            }
        }
        var types=new ArrayList<>(List.of(0,1,2,3,4,5));
        Collections.shuffle(types,rng);
        var spawns=new ArrayList<Integer>();
        for(int i=2;i<count()-1;i++)spawns.add(i);
        Collections.shuffle(spawns,rng);
        int n=new int[]{2,3,4,2}[stage]+rng.nextInt(stage==1||stage==2?3:2);
        for(int i=0;i<n;i++)rivals.add(new Rival(types.get(i),i==0?1:spawns.get(i-1),stage));
        var kit=m.r.kit;
        for(int i=1;i<count()-1;i++){
            if(sites[i]==4)stock.get(i).add(RaidKit.stone());
            if(sites[i]==4||sites[i]==7)stock.get(i).add(RaidKit.roll(kit.random,stage));
        }
        int card=3+stage;
        kit.charges[card]++;
        news("获得 "+RaidKit.SKILLS[card]+" · 按 P 使用");
        reveal(0,1);
        news("进入"+name+"，发现 "+n+" 名冒险者");
    }
    int count(){return cols*rows;}
    int distance(int a,int b){return Math.abs(a/cols-b/cols)+Math.abs(a%cols-b%cols);}
    boolean seen(int i){return (known&(1<<i))!=0;}
    boolean visited(int i){return (visited&(1<<i))!=0;}
    int remaining(int i){return stock.get(i).size()+left.get(i).size();}
    void reveal(int at,int radius){
        visited|=1<<at;
        for(int i=0;i<count();i++)if(distance(at,i)<=radius)known|=1<<i;
    }
    Rival at(int i){for(var a:rivals)if(a.pos==i)return a;return null;}
    Rival contact(){return at(pos);}
    private void news(String text){
        if(log.size()==4)log.remove(0);
        log.add(String.format("%02d  %s",turn,text));
    }
    String phase(){return turn>30?"侵蚀 · 每步失去 3 生命":turn>=26?"最终撤离":turn>=21?"深渊侵蚀":turn>=11?"躁动":"平静";}
    private int step(int from,int to){
        if(from==to)return from;
        if(from%cols!=to%cols)return from+Integer.signum(to%cols-from%cols);
        return from+Integer.signum(to-from)*cols;
    }
    private int goal(Rival a){
        if(a.leaving()||turn>=24)return count()-1;
        if(a.kind==0||a.kind==3||a.kind==5)
            for(var target:rivals)if(target!=a&&target.pos>=0&&target.rich())return target.pos;
        if(stealth==0&&Rival.TYPES[a.kind].equals("掠夺者")&&distance(a.pos,pos)<=2)return pos;
        int best=count()-1,score=-999;
        for(int i=1;i<count()-1;i++){
            if(remaining(i)==0)continue;
            int weight=sites[i]==7?4:sites[i]==5?2:0;
            int v=(a.kind==0||a.kind==4?weight:0)-distance(a.pos,i);
            if(v>score){score=v;best=i;}
        }
        return best;
    }
    private void move(Rival a){
        if(a.pos<0)return;
        if(a.pos==count()-1){
            news(a.name()+" 已携带 "+a.value()+" 金物资离开");
            a.pos=-1;return;
        }
        if(a.pos==pos&&turn>1&&turn%2==0&&!a.leaving())return;
        if(!a.leaving()&&turn<24&&remaining(a.pos)>0){
            var src=left.get(a.pos).isEmpty()?stock.get(a.pos):left.get(a.pos);
            var item=src.remove(0);a.pack.add(item);
            if(item.value>=3000)news("悬赏 · "+a.name()+" 携带珍宝");
            else if(seen(a.pos))news(SITES[sites[a.pos]]+" 有人翻找物资");
            return;
        }
        int dest=step(a.pos,goal(a));
        if(dest==a.pos)return;
        var b=at(dest);
        if(b!=null){
            if(dest!=pos&&dest!=count()-1&&(b.rich()||rng.nextInt(3)==0)){
                var f=a.fighter(rng);f.pair(b.fighter(rng),false);
                for(int t=0;t<10&&f.hp>0&&f.enemyHp>0&&!f.escaped;t++){
                    for(int code:RivalPlan.choose(f))f.play(f.hand.indexOf(code));
                    if(f.hp>0&&f.enemyHp>0)f.end();
                }
                a.hp=f.hp;b.hp=f.enemyHp;
                news(SITES[sites[dest]]+" 附近传来决斗声");
                for(var loser:List.of(a,b))if(loser.hp<=0){
                    left.get(dest).addAll(loser.pack);loser.pack.clear();loser.pos=-1;
                    news(loser.name()+" 留下了行囊");
                }
                if(f.escaped)b.pos=-1;
            }
            return;
        }
        a.pos=dest;
    }
    void advance(RaidRoute m,int cost){
        for(int i=0;i<cost;i++){
            turn++;
            if(turn==11||turn==21||turn==26||turn==31)news("区域进入"+phase());
            if(stasis>0)stasis--;
            else{
                if(!m.stepDanger())return;
                if(turn>30&&!m.r.suffer(3))return;
                if(turn>=11)m.raise(turn>=21?2:1);
            }
            for(var a:rivals)move(a);
            if(stealth>0)stealth--;
        }
    }
    void finishDuel(RaidRoute m){
        var a=duelist;
        a.hp=m.fight.enemyHp;a.pos=-1;
        if(m.fight.escaped)news(a.name()+" 带着行囊撤离了");
        else{
            m.container=a.name()+"的行囊";
            m.loot.addAll(a.pack);a.pack.clear();
            m.r.win(25);m.r.gold+=100;
            news("决斗胜利 · 100 金和 25 经验");
        }
        duelist=null;m.fight=null;
        advance(m,2);
    }
    private static void add(ArrayList<RaidAction> out,String label,String detail,Runnable action,boolean confirm){
        out.add(new RaidAction("探索",label,detail,action,confirm));
    }
    void actions(RaidRoute m,ArrayList<RaidAction> out){
        Raid r=m.r;
        for(int i=0;i<count();i++){
            int to=i;
            add(out,"前往 "+(i+1),haste?"疾行生效，本次移动免费":"移动消耗 1 回合",distance(pos,i)!=1?null:()->{
                pos=to;reveal(pos,1);if(haste)haste=false;else advance(m,1);
            },false);
        }
        boolean cache=!left.get(pos).isEmpty(),locked=sites[pos]==7&&!cache;
        int time=locked?2:1;
        String what=cache?"遗留行囊":locked?"强开金库":sites[pos]==1?"搜查书架":sites[pos]==2?"搜查药箱":"搜索物资";
        add(out,what+" · "+time+" 回合",locked?"额外增加 8 威胁":"逐件搜寻",remaining(pos)==0?null:()->{
            var source=cache?left.get(pos):stock.get(pos);
            m.container=SITES[sites[pos]]+" · "+what;
            int take=cache?Math.min(4,source.size()):1;
            while(take-->0)m.loot.add(source.remove(0));
            if(!cache&&sites[pos]==1)news(r.kit.bookshelf());
            if(locked)m.raise(8);
            m.extraFind();
            advance(m,time);
        },locked);
        add(out,"侦察 · 1 回合","揭开周围迷雾",()->{
            reveal(pos,event==1?3:2);
            for(var a:rivals)if(a.pos>=0&&distance(pos,a.pos)<=1)a.scanned=true;
            advance(m,1);news("邻近冒险者的情报已更新");
        },false);
        add(out,"返回主路","本段区域将关闭，携带所有物品继续走卷轴路线。此操作不会撤离归仓。",m::leaveZone,true);
        add(out,m.abyss()?"深渊禁止撤离":"地下通道撤离","立刻结束远征，所带物品归仓。",sites[pos]==8&&!m.abyss()?m::extract:null,true);
        var a=contact();
        if(a==null)return;
        add(out,"发起决斗","决斗结算消耗 2 回合。胜利可搜查实际行囊，阵亡会失去未保护的物品。",()->{
            duelist=a;
            m.fight=new RaidFight(r.job,r.hp,0,m.floor+1,r.kit.combatDeck(r),r.rng.nextLong(),r.equipped("sword"),r.equipped("armor"),r.maxHp);
            r.kit.prepare(r,m.fight);
            m.fight.forgeDamage=r.forge("sword");m.fight.shield+=2*r.forge("armor");
            m.fight.pair(a.fighter(rng),a.rich());
        },true);
        var item=a.offer();
        int price=item==null?0:item.value*(event==2?7:10)/10;
        boolean trade=item!=null&&r.gold>=price&&RaidGrid.fits(r.bag,r.bagSize,item);
        add(out,item==null?"暂无商品":"买入 "+item.label()+" · "+price+" 金","获得该物品，交易消耗 1 回合。",
            !trade?null:()->{a.pack.remove(item);r.bag.add(item);r.gold-=price;advance(m,1);},true);
        add(out,"交换情报","获得金库和通道位置，消耗 1 回合",()->{
            for(int i=0;i<count();i++)if(sites[i]>=7)known|=1<<i;
            a.scanned=true;advance(m,1);news("已标记金库与通道");
        },false);
        add(out,"付费劝离","支付 80 金让对方带着物资离开，消耗 1 回合。",r.gold<80?null:()->{
            r.gold-=80;a.pos=-1;advance(m,1);news(a.name()+" 接受协商，离开区域");
        },true);
    }
}
