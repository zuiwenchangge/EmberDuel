package com.it.zuiwen.ui;

import com.it.zuiwen.domain.Consumable;
import java.util.Arrays;
import java.util.Random;

/** 每章十战，岔路由章节控制，随机事件和精英掉落保持独立。 */
public final class Tower {
    public static final int FLOORS=10;
    public enum Phase { MAP, EVENT, RESULT, BATTLE }
    public enum Event {
        FORGE("荒废熔炉","炉火还在燃烧，余温只够淬炼一件装备。","淬火  ·  攻击 +8","铸甲  ·  防御 +7"),
        WELL("月下灵泉","池水映出远方的钟塔。你只能取走一捧。","饮泉  ·  生命 +70","灌注  ·  攻击 +6，蓝量 +25"),
        HERBS("林中药师","药师递来两个药瓶，示意你选一个带走。","赤露  ·  生命 +55，攻击 +3","青露  ·  防御 +5，蓝量 +20"),
        BELL("断崖残钟","铜钟里封着余火。钟声可以唤醒它。","敲钟  ·  攻击 +6，防御 +3","引火  ·  生命上限和生命 +50"),
        COOK("守夜人","守夜人揭开了锅盖，汤里飘出草药香。","共餐  ·  生命 +65，蓝量 +15","打包  ·  白玉汤 ×2，防御 +3"),
        WOLF("霜狼山隘","霜狼在岔路口停了下来，回望你的脚步。","同行  ·  攻击 +5，防御 +3","守望  ·  生命 +45，防御 +4");
        public final String title,story,left,right;
        Event(String title,String story,String left,String right){
            this.title=title;this.story=story;this.left=left;this.right=right;
        }
    }
    public record Node(int foe,Event event) {
        public String name(){return Duel.foeName(foe);}
        public String description(){return name()+(event==null?"":"  ·  "+event.title);}
    }
    // links[row][from] 的各位对应下一层可选节点，row 为目标层下标。
    private final int[][] links=new int[FLOORS][];
    boolean originalMap;
    private final Node[][] floors=new Node[FLOORS][];
    private final int[] path=new int[FLOORS];
    public final Duel duel;
    private Phase phase=Phase.MAP;
    private int index,chapter=1;
    int legacyChapter,classicThrough;
    public Chapter region(){return chapter<=classicThrough?Chapter.BELL:Chapter.at(chapter);}
    public Chapter upcoming(){return Chapter.at(chapter+1);}
    public boolean linked(int row,int from,int to){
        return row>0&&row<FLOORS&&from>=0&&from<count(row-1)&&to>=0&&to<count(row)
                &&(links[row][from]&(1<<to))!=0;
    }
    private String result="";

    public Tower(String player,int[] points,Random random){
        this(player,points,random,Loadout.Job.WARRIOR);
    }
    public Tower(String player,int[] points,Random random,Loadout.Job job){
        this(player,points,random,job,null);
    }
    Tower(String player,int[] points,Random random,Loadout.Job job,Long savedSeed){
        duel=new Duel(player,points,random,true,job,true,savedSeed);
        if(savedSeed==null)generate();
    }
    public void equip(Loadout.Item item){
        if(phase==Phase.BATTLE)throw new IllegalStateException("交战中不可换装");
        duel.kit.toggle(item);
    }
    public void selectSkill(int index){
        if(phase==Phase.BATTLE)throw new IllegalStateException("交战中不可更换技能");
        duel.kit.select(index);
        attune(Loadout.Style.BASE);
    }
    public void attune(Loadout.Style style){
        if(phase==Phase.BATTLE)throw new IllegalStateException("交战中不可更换流派");
        duel.kit.attune(style);
        duel.effects=Effects.NONE;
        for(int i=1;i<=2;i++)duel.hero.skillList.set(i,duel.kit.selected(i).title);
    }
    private void generate(){
        originalMap=false;
        Arrays.fill(path,-1);
        index=0;
        Random rng=new Random(duel.runSeed^(chapter*0x9e3779b97f4a7c15L));
        // 第 4、7 层交替展开，保证任一路径至少五次选择，章中至少有一处三岔口。
        int middle=3+rng.nextInt(2);
        int[] widths={3,4+rng.nextInt(2),3,middle,5,3,7-middle,5,3,1};
        floors[0]=new Node[]{new Node(0,null),new Node(1,null),new Node(3,null)};
        for(int row=1;row<FLOORS;row++){
            int width=widths[row];
            links[row]=connect(rng,widths[row-1],width);
            if(row==FLOORS-1){
                floors[row]=new Node[]{new Node(region().boss,null)};
                break;
            }
            floors[row]=new Node[width];
            var events=Event.values();
            int first=rng.nextInt(4),eliteParity=rng.nextInt(2),elite=rng.nextInt(5);
            for(int lane=0;lane<width;lane++){
                // 同层事件不重复，精英和普通交错，任何精英层都能绕行。
                int pick=lane+rng.nextInt(events.length-lane);
                Event event=events[pick];
                events[pick]=events[lane];
                int foe=(first+lane)%4;
                if(row%3==1&&lane%2==eliteParity)foe=5+(elite+lane/2)%5;
                floors[row][lane]=new Node(foe,event);
            }
        }
    }

    // 相邻路线共享一个边界节点，分叉与汇合按顺序排布，连线不交叉。
    private static int[] connect(Random rng,int from,int to){
        int[] edges=new int[from];
        int shift=rng.nextInt(from);
        int start=0;
        for(int i=0;i<from;i++){
            int end=((i+1)*(to-1)+shift)/from;
            for(int j=start;j<=end;j++)edges[i]|=1<<j;
            start=end;
        }
        return edges;
    }

    private void generateOriginal(Random mapRandom){
        floors[0]=new Node[]{new Node(0,null)};
        for(int i=1;i<FLOORS-1;i++){
            floors[i]=new Node[i%3==0?1:2];
            int foe=mapRandom.nextInt(4);
            Event[] events=Event.values();
            int e=mapRandom.nextInt(events.length);
            for(int j=0;j<floors[i].length;j++){
                floors[i][j]=new Node(foe,events[e]);
                foe=(foe+1+mapRandom.nextInt(3))%4;
                e=(e+1+mapRandom.nextInt(events.length-1))%events.length;
            }
        }
        floors[FLOORS-1]=new Node[]{new Node(region().boss,null)};
        for(int row=1;row<FLOORS;row++){
            links[row]=new int[count(row-1)];
            for(int a=0;a<count(row-1);a++)for(int b=0;b<count(row);b++)
                if(region().linked(row,a,b))links[row][a]|=1<<b;
        }
    }
    public int chapter(){return chapter;}
    void restore(int savedChapter,int next,Phase stage,int[] lanes,String effect)throws java.io.IOException{
        if(originalMap){
            Random old=new Random(duel.runSeed);
            for(chapter=1;chapter<savedChapter;chapter++)generateOriginal(old);
            generateOriginal(old);
        }else{
            chapter=savedChapter;
            generate();
        }
        Arrays.fill(path,-1);
        for(int i=0;i<FLOORS;i++){
            index=i;
            if(i<next||i==next&&stage!=Phase.MAP){
                if(!canEnter(lanes[i]))throw new java.io.IOException("无效路线");
                path[i]=lanes[i];
            }else if(lanes[i]!=-1)throw new java.io.IOException("未抵达的路线");
        }
        index=next;phase=stage;result=effect;
        int cleared=(chapter-1)*FLOORS+index;
        if(stage==Phase.BATTLE){
            if(current().foe()!=duel.foe)throw new java.io.IOException("敌人不匹配");
            if(!duel.enemy.isAlive())cleared++;
        }else if(stage!=Phase.MAP&&current().event()==null)throw new java.io.IOException("不存在的事件");
        if(cleared!=duel.wins||stage!=Phase.BATTLE&&(!duel.hero.isAlive()||duel.rewardPending()))
            throw new java.io.IOException("进度不一致");
    }
    public int floor(){return index+1;}
    public int count(int row){return floors[row].length;}
    public Node node(int row,int lane){
        Node original=floors[row][lane];
        if(!originalMap||row%3!=1||legacyChapter==chapter)return original;
        // 独立随机流，不改变旧地图的事件和后续楼层。
        var rng=new Random(duel.runSeed ^ (chapter*0x9e3779b97f4a7c15L) ^ (row*0x714d51L));
        return rng.nextInt(2)==lane?new Node(5+rng.nextInt(5),original.event()):original;
    }
    public int visited(int row){return path[row];}
    public Phase phase(){return phase;}
    public int routeCount(){
        if(phase!=Phase.MAP)return 0;
        return index==0?count(0):Integer.bitCount(links[index][path[index-1]]);
    }
    public int lane(int option){
        if(phase!=Phase.MAP || option<0 || option>=routeCount())throw new IllegalArgumentException("无此路线");
        for(int lane=0;lane<count(index);lane++)if(canEnter(lane)&&option--==0)return lane;
        throw new IllegalStateException("路线与连线不一致");
    }
    public String result(){return result;}
    public Node current(){return node(index,path[index]);}
    public boolean canEnter(int lane){
        return phase==Phase.MAP && lane>=0 && lane<count(index)
                && (index==0 || linked(index,path[index-1],lane));
    }
    public void enter(int lane){
        if(!canEnter(lane))throw new IllegalStateException("该路线不可通行");
        path[index]=lane;
        if(current().event()==null)fight();
        else phase=Phase.EVENT;
    }
    public void decide(int choice){
        if(phase!=Phase.EVENT || choice<0 || choice>1)throw new IllegalStateException("不可重复选择事件");
        var h=duel.hero;
        boolean first=choice==0;
        int hp=h.HP,mp=h.mp,atk=h.attack,def=h.defense,max=h.maxHP,items=h.packageList.size();
        switch(current().event()){
            case FORGE -> {if(first)h.attack+=8;else h.defense+=7;}
            case WELL -> {if(first)h.heal(70);else {h.attack+=6;h.mp+=25;}}
            case HERBS -> {if(first){h.heal(55);h.attack+=3;}else {h.defense+=5;h.mp+=20;}}
            case BELL -> {if(first){h.attack+=6;h.defense+=3;}else {h.maxHP+=50;h.heal(50);}}
            case COOK -> {
                if(first){h.heal(65);h.mp+=15;}
                else {for(int i=0;i<2;i++)h.packageList.add(new Consumable("白玉汤",50));h.defense+=3;}
            }
            case WOLF -> {if(first){h.attack+=5;h.defense+=3;}else {h.heal(45);h.defense+=4;}}
        }
        h.mp=Math.min(h.maxMP,h.mp);
        StringBuilder effects=new StringBuilder();
        add(effects,"生命上限",h.maxHP-max);add(effects,"生命",h.HP-hp);add(effects,"蓝量",h.mp-mp);
        add(effects,"攻击",h.attack-atk);add(effects,"防御",h.defense-def);
        add(effects,"白玉汤",h.packageList.size()-items);
        result=effects.isEmpty()?"生命已满，泉水没有额外效果":effects.toString().trim();
        duel.log.add(current().event().title+"  ·  "+result);
        phase=Phase.RESULT;
    }
    private static void add(StringBuilder b,String name,int amount){
        if(amount>0)b.append(name).append(" +").append(amount).append("   ");
    }
    public void fight(){
        if(phase!=Phase.RESULT && !(phase==Phase.MAP && path[index]>=0 && current().event()==null))
            throw new IllegalStateException("请先选择路线并处理事件");
        if(duel.wins!=0)duel.encounter(current().foe());
        else if(duel.foe!=current().foe())duel.chooseOpening(current().foe());
        phase=Phase.BATTLE;
    }
    public void proceed(){
        if(phase!=Phase.BATTLE || duel.enemy.isAlive() || !duel.hero.isAlive() ||
            duel.rewardPending() || duel.wins!=(chapter-1)*FLOORS+floor())
            throw new IllegalStateException("请先完成当前战斗并领取奖励");
        duel.sold=0;
        if(++index==FLOORS){chapter++;generate();}
        phase=Phase.MAP;
    }
}
