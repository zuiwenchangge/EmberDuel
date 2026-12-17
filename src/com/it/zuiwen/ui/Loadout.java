package com.it.zuiwen.ui;

import java.util.*;
import static com.it.zuiwen.ui.Loadout.Skill.*;

/** 本局获得的装备、遗物和技能。只读取角色基础数值，不反复写入加成。 */
public final class Loadout {
    public enum Skill {
        CRUSH("强力攻击","造成 180% 攻击伤害"),
        BASH("盾击","145% 攻击，另加自身防御"),
        DRAIN("生命汲取","随机恢复 0～20 生命"),
        RALLY("战地包扎","恢复 14 生命，另加一半防御"),
        AMBUSH("伏影刺","160% 攻击，首回合为 210%"),
        FINISH("残月斩","150% 攻击，敌方半血及以下为 230%"),
        SIPHON("饮血术","恢复 12 生命，敌方半血及以下恢复 26"),
        VEIL("暗影潜行","恢复 16 生命并返还 5 蓝量"),
        ICE("冰锥术","155% 攻击，忽略一半敌方防御"),
        COMET("坠星术","150% 攻击，加消耗前蓝量的一半"),
        SPRING("星泉","恢复 16 生命并返还 4 蓝量"),
        FLUX("月华","恢复 12 生命，另加当前所缺蓝量的三分之一"),
        REND("裂甲斩","145% 攻击，破甲 2 回合"),
        ROAR("赤血战吼","恢复 18，获得 2 回合战意"),
        AEGIS("壁垒冲击","130% 攻击加防御，本回合护盾 12"),
        KEEP("坚城","恢复 16，本回合护盾 24"),
        VENOM("毒牙","130% 攻击，叠加 1 层毒"),
        MIASMA("青蛇露","恢复 15，叠加 1 层毒"),
        REAP("夺影斩","155% 攻击，刻印或引爆"),
        RAVEN("夜鸦","恢复 18，刻下 2 回合影印"),
        EMBER("炎爆","150% 攻击，灼烧 2 回合"),
        PHOENIX("涅槃","恢复 18，引燃敌人 2 回合"),
        SHARD("霜棱","145% 攻击，寒冷 2 回合"),
        BLIZZARD("冰封","恢复 16，冻结寒冷目标 1 回合");
        public final String title,description;
        Skill(String title,String description){this.title=title;this.description=description;}
    }
    public enum Job {
        WARRIOR("战士","稳扎稳打，擅长正面强攻",100,10,50,"普通攻击",CRUSH,BASH,DRAIN,RALLY),
        ROGUE("刺客","先手突袭，追击残血敌人",85,13,50,"疾刺",AMBUSH,FINISH,SIPHON,VEIL),
        MAGE("法师","远程施法，穿透敌方防御",80,10,70,"星火",ICE,COMET,SPRING,FLUX);
        public final String title,style,basic;
        public final int hp,atk,mp;
        private final Skill[] skills;
        Job(String title,String style,int hp,int atk,int mp,String basic,Skill... skills){
            this.title=title;this.style=style;this.hp=hp;this.atk=atk;this.mp=mp;this.basic=basic;this.skills=skills;
        }
        public Skill skill(int index){return skills[index];}
    }

    public enum Style {
        BASE("常规",null,null,null,"自由搭配已解锁的技能","在角色页调整攻击和恢复技能"),
        SUNDER("破阵",Job.WARRIOR,REND,ROAR,"破甲期间，敌人受到的直接伤害提高 30%","战意使攻击 +8，可与破甲叠加"),
        BULWARK("铁壁",Job.WARRIOR,AEGIS,KEEP,"护盾抵挡本回合伤害，回合结束消失","成功挡伤后，下回合攻击 +8"),
        TOXIN("毒刃",Job.ROGUE,VENOM,MIASMA,"每层毒每回合造成 6 伤害，最多 3 层","叠毒刷新至 3 回合，普攻每层额外加 4 威力"),
        SHADE("影袭",Job.ROGUE,REAP,RAVEN,"夺影斩首次刻印，影印持续 2 回合","普攻或夺影斩引爆影印，额外加 80% 攻击"),
        BLAZE("炽焰",Job.MAGE,EMBER,PHOENIX,"灼烧每回合造成 12 伤害，再次引燃刷新","普攻命中灼烧目标，额外回复 6 蓝量"),
        RIME("霜华",Job.MAGE,SHARD,BLIZZARD,"寒冷让敌人伤害降低 30%，冰封消耗寒冷","冻结使敌人跳过行动，首领改为伤害降低 60%");
        public final String title,rule,combo;
        public final Job job;
        public final Skill strike,restore;
        Style(String title,Job job,Skill strike,Skill restore,String rule,String combo){
            this.title=title;this.job=job;this.strike=strike;this.restore=restore;this.rule=rule;this.combo=combo;
        }
        public static Style of(Job job,int lane){
            if(lane<0||lane>1)throw new IllegalArgumentException("流派不存在");
            return values()[1+job.ordinal()*2+lane];
        }
    }

    public enum Item {
        BLADE("赤铁剑","攻击 +1"),
        FANG("暮影刃","攻击技能威力 +3"),
        PLATE("铜鳞甲","防御 +1"),
        CLOAK("林地披风","首回合减伤 5，最低受伤 1"),
        GEM("蓝晶坠","恢复技能额外返还 5 蓝量"),
        RING("红玉戒","恢复技能额外恢复 6 生命"),
        PLUME("风羽","普攻后回复 3 蓝量"),
        BELL("古钟","首回合攻击威力 +3"),
        EYE("夜瞳","敌人半血及以下时威力 +3"),
        SEED("春芽","食物额外恢复 12 生命"),
        ASH("凰羽","自身半血及以下时威力 +4"),
        GLASS("时砂","每逢第 3、6、9… 回合威力 +5"),
        FLAME("焰心剑","攻击 +3，命中回复 3 生命"),
        FROST("寒月刃","攻击技能忽略 8 防御"),
        AZURE("苍蓝甲","防御 +4"),
        NIGHT("夜幕披风","每回合减伤 15%，最低受伤 1"),
        SUN("日轮坠","普攻后回复 6 蓝量"),
        CROWN("星冕","自身半血及以下时攻击 +9");
        public final String title,effect;
        Item(String title,String effect){this.title=title;this.effect=effect;}
        public boolean relic(){return ordinal()>=6&&ordinal()<12;}
        public int slot(){return ordinal()%6/2;}
        public int tier(){
            return switch(this){
                case BLADE,PLATE,GEM->0;
                case FANG,CLOAK,RING->1;
                case FROST,AZURE->2;
                case NIGHT,SUN->3;
                case FLAME,CROWN->4;
                default->-1;
            };
        }
        public String quality(){return relic()?"遗物":new String[]{"普通","优秀","稀有","史诗","传说"}[tier()];}
    }
    public final Job job;
    public static final String[] SLOTS={"武器","护甲","饰品"};
    private final EnumSet<Item> owned=EnumSet.noneOf(Item.class);
    private final Item[] equipped=new Item[3];
    private final boolean[] alternate=new boolean[2];
    private final List<Item> finds=new ArrayList<>();
    private final List<Item> relicDeck=new ArrayList<>();
    private final Item[] gearOrder=new Item[6];
    private int victories;

    Loadout(Job job,Random loot){
        this.job=job;
        for(int i=0;i<3;i++){
            int flip=loot.nextBoolean()?1:0;
            gearOrder[i]=Item.values()[i*2+flip];
            gearOrder[i+3]=Item.values()[i*2+1-flip];
        }
        for(Item item:Item.values())if(item.relic())relicDeck.add(item);
        Collections.shuffle(relicDeck,loot);
    }
    public boolean owns(Item item){return owned.contains(item);}
    public boolean active(Item item){return item.relic()?owns(item):equipped[item.slot()]==item;}
    public List<Item> finds(){return List.copyOf(finds);}
    private Style style=Style.BASE;
    public Style style(){return style;}
    void attune(Style next){
        if(next==null||next!=Style.BASE&&next.job!=job)throw new IllegalArgumentException("职业与流派不符");
        style=next;
    }
    public Skill selected(int card){
        return style==Style.BASE?standard(card):card==1?style.strike:style.restore;
    }
    public Skill standard(int card){return job.skill((card-1)*2+(alternate[card-1]?1:0));}
    public static int unlockAt(int index){return switch(index){case 1->2;case 3->5;default->0;};}
    public boolean unlocked(int index){return index>=0&&index<4&&victories>=unlockAt(index);}
    public String newSkill(){return victories==2?job.skill(1).title:victories==5?job.skill(3).title:"";}
    void toggle(Item item){
        if(!owns(item)||item.relic())throw new IllegalStateException("该物品不可更换");
        equipped[item.slot()]=active(item)?null:item;
    }
    void select(int index){
        if(!unlocked(index))throw new IllegalStateException("技能尚未解锁");
        alternate[index/2]=index%2==1;
    }
    private final int[] levels=new int[Item.values().length];
    public Item equipped(int slot){return equipped[slot];}
    public int level(Item item){return item==null?0:levels[item.ordinal()];}
    public int bonus(int slot){return level(equipped[slot])*(slot==2?2:1);}
    public String label(Item item){return item.title+(level(item)>0?" +"+level(item):"");}
    void upgrade(Item item){
        if(item.relic()||!owns(item)||level(item)>=3)throw new IllegalStateException("无法继续强化");
        levels[item.ordinal()]++;
    }
    Item treasure(long seed){
        int offset=new Random(seed).nextInt(6);
        for(int i=0;i<6;i++){
            Item candidate=Item.values()[12+(offset+i)%6];
            if(!owns(candidate))return candidate;
        }
        return null;
    }
    void grant(Item item,boolean victory){
        if(item.ordinal()<12||!owned.add(item))throw new IllegalStateException("无效的远征装备");
        if(victory)finds.add(item);
        if(equipped[item.slot()]==null)equipped[item.slot()]=item;
    }
    void restoreFind(Item item){finds.add(item);}
    private void obtain(Item item){
        if(!owned.add(item))return;
        finds.add(item);
        if(!item.relic()&&equipped[item.slot()]==null)equipped[item.slot()]=item;
    }
    void collect(int wins,boolean boss){
        if(wins<=victories)return;
        victories=wins;
        finds.clear();
        int which=switch(wins){case 1->0;case 2->1;case 4->2;case 5->3;case 7->4;case 8->5;default->-1;};
        if(which>=0)obtain(gearOrder[which]);
        if((wins%10==2||wins%10==5||wins%10==8||boss)&&!relicDeck.isEmpty())
            obtain(relicDeck.remove(relicDeck.size()-1));
    }
}
