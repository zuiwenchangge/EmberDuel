package com.it.zuiwen.ui;

import com.it.zuiwen.domain.EnemyCharater;
import com.it.zuiwen.domain.HeroCharater;
import com.it.zuiwen.domain.Consumable;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import static com.it.zuiwen.ui.Loadout.Item.*;
import static com.it.zuiwen.ui.Loadout.Style.*;
import static com.it.zuiwen.ui.Loadout.Skill.*;

/** 把原来 Scanner 等待输入的循环拆成事件，供图形界面分步播放。 */
public final class Duel {
    public static final int BOSS=4,QUEEN=10,DRAGON=11;
    private static final String[] NAMES={"初级战士","敏捷刺客","重装坦克","神秘法师","灰烬钟王","血翼骑士","符石守卫","幽影刺客","熔岩巨像","亡灵法师","霜镜女皇","蚀月魔龙"};
    Effects effects=Effects.NONE;
    int lastTick;
    public String status(){return effects.label(kit.style(),boss());}
    public int gold;
    int sold;
    public boolean seal,revived;
    Loadout.Item eliteLoot;
    boolean interrupted;
    public static boolean isBoss(int id){return id==BOSS||id==QUEEN||id==DRAGON;}
    public static boolean isElite(int id){return id>BOSS&&id<QUEEN;}
    public boolean elite(){return isElite(foe);}
    public int bounty(){return boss()?80:elite()?60:24;}
    public static int sprite(int foe){return foe>BOSS?foe+3:foe+1;}
    public static String rule(int foe){
        return switch(foe){
            case 5 -> "命中吸血 30%";
            case 6 -> "每 3 回合防御";
            case 7 -> "每 4 回合连续攻击两次";
            case 8 -> "半血后伤害 +40%";
            case 9 -> "首次倒下复活 1/3 血";
            default -> "";
        };
    }
    public static String foeName(int index){return NAMES[index];}
    public boolean boss(){return isBoss(foe);}
    private boolean enraged;
    public boolean enraged(){return enraged;}
    public final HeroCharater hero;
    public final Loadout kit;
    final long runSeed;
    public EnemyCharater enemy;
    public final List<String> log = new ArrayList<>();
    public int wins, round, foe;
    public static final List<String> FOODS = List.of("桃子","煎蛋","花酿鸡","黑背鲈鱼","白玉汤");
    private static final String[] TAUNTS = {
        "这就倒了？我才刚热完身呢！",
        "下次记得带点吃的，别空着肚子来。",
        "塔顶的风景，我替你看了。",
        "要不再练两招？我就在这儿等你。",
        "脚下是石板，可不是给你铺的床。"
    };
    public String taunt="";
    public Consumable drop;
    public int manaRestored;
    public enum Reward { STRENGTH, REST }
    private boolean settled;
    private Reward chosen;
    private int recovered;
    public boolean special;
    private final Random random;
    private final FightingGame rules = new FightingGame();

    public Duel(String name, int[] points, Random random, boolean preview) {
        this(name,points,random,preview,Loadout.Job.WARRIOR);
    }

    Duel(String name, int[] points, Random random, boolean preview,Loadout.Job job) {
        this(name,points,random,preview,job,false,null);
    }

    Duel(String name,int[] points,Random source,boolean preview,Loadout.Job job,boolean tower,Long savedSeed){
        // 爬塔使用可恢复的随机序列，地图、掉落和战斗相互独立。
        int first=preview?0:source.nextInt(4);
        boolean intent=source.nextBoolean();
        runSeed=savedSeed==null?source.nextLong():savedSeed;
        random=tower?new BattleRandom(runSeed):source;
        if (points.length != 3 || points[0] < 0 || points[1] < 0 || points[2] < 0
                || points[0] + points[1] + points[2] != 20) throw new IllegalArgumentException("需要分配 20 点");
        hero = new HeroCharater(name, job.hp + points[0]*10, job.atk + points[1]*2, points[2]);
        hero.mp=hero.maxMP=job.mp;
        hero.skillList.addAll(List.of(job.basic,job.skill(0).title,job.skill(2).title));
        encounter(first,intent);
        kit=new Loadout(job,new Random(runSeed^0x594c7912L));
    }

    public void next() {
        if (rewardPending()) throw new IllegalStateException("请先选择一项奖励");
        encounter(random.nextInt(4));
    }

    void encounter(int index) {
        encounter(index,isBoss(index) || random.nextBoolean());
    }
    void chooseOpening(int index){
        // 首战尚未开始，替换预览敌人，沿用已生成的意图。
        log.clear();
        encounter(index,special);
    }
    private void encounter(int index,boolean intent) {
        if(rewardPending())throw new IllegalStateException("请先选择一项奖励");
        effects=Effects.NONE;lastTick=0;
        enraged=false;revived=false;interrupted=false;eliteLoot=null;
        settled = false;
        chosen = null;
        drop=null;
        manaRestored=0;
        foe = index;
        enemy = opponent(index,wins);
        round = 1;
        special = elite()?eliteSpecial():intent;
        log.add("第 " + (wins+1) + " 战  ·  遭遇" + enemy.name);
    }
    // 图鉴和实战共用同一套基础属性与成长规则。
    static EnemyCharater opponent(int index,int wins){
        var enemy = switch (index) {
            case 0 -> new EnemyCharater(foeName(index), 80, 15, 10, "猛击");
            case 1 -> new EnemyCharater(foeName(index), 60, 20, 5, "快速攻击");
            case 2 -> new EnemyCharater(foeName(index), 120, 10, 20, "防御姿态");
            case 3 -> new EnemyCharater(foeName(index), 70, 25, 8, "火球术");
            case BOSS -> new EnemyCharater(foeName(index), 175, 20, 8, "焚天钟鸣");
            case QUEEN -> new EnemyCharater(foeName(index),186,18,9,"冰棱");
            case DRAGON -> new EnemyCharater(foeName(index),218,21,12,"蚀月吐息");
            case 5 -> new EnemyCharater(foeName(index),105,19,9,"鲜血汲取");
            case 6 -> new EnemyCharater(foeName(index),138,17,17,"符石屏障");
            case 7 -> new EnemyCharater(foeName(index),99,23,6,"致命双刃");
            case 8 -> new EnemyCharater(foeName(index),128,19,12,"熔岩狂怒");
            case 9 -> new EnemyCharater(foeName(index),94,20,8,"冥火");
            default -> throw new IllegalArgumentException("未知对手");
        };
        // 前三战维持入门难度，之后每三胜略微提高敌人属性。
        int tier=wins/3;
        enemy.maxHP += wins*10+tier*2;
        enemy.HP = enemy.maxHP;
        enemy.attack += wins*3+tier/2;
        enemy.defense += wins*2;
        return enemy;
    }

    private boolean eliteSpecial(){
        return foe==5||foe==6&&round%3==0||foe==7&&round%4==0||foe==8&&enraged||foe==9;
    }
    public int attack(){return hero.attack+(effects.vigor()>0?8:0)+kit.bonus(0)+(kit.active(FLAME)?3:0)
            +(kit.active(CROWN)&&hero.HP*2<=hero.maxHP?9:0)+(kit.active(BLADE)?1:0);}
    public int defense(){return hero.defense+kit.bonus(1)+(kit.active(AZURE)?4:0)+(kit.active(PLATE)?1:0);}
    private boolean wounded(){return enemy.HP*2<=enemy.maxHP;}

    // 在扣费之前计算，保证手牌预览和实际结算使用同一组数值。
    private int rawDamage(int card){return rawDamage(card,true);}
    private int rawDamage(int card,boolean includeMark){
        int power=attack(),armor=enemy.defense;
        if(card==1){
            power=switch(kit.selected(1)){
                case REND,SHARD -> power*145/100;
                case AEGIS -> power*130/100+defense();
                case VENOM -> power*130/100;
                case REAP -> power*155/100;
                case EMBER -> power*150/100;
                case CRUSH -> power*180/100;
                case BASH -> power*145/100+defense();
                case AMBUSH -> power*(round==1?210:160)/100;
                case FINISH -> power*(wounded()?230:150)/100;
                case ICE -> {armor/=2;yield power*155/100;}
                case COMET -> power*150/100+hero.mp/2;
                default -> throw new IllegalStateException("攻击技能槽错误");
            };
            if(kit.active(FROST))armor=Math.max(0,armor-8);
            if(kit.active(FANG))power+=3;
        }
        if(kit.active(BELL)&&round==1)power+=3;
        if(kit.active(EYE)&&wounded())power+=3;
        if(kit.active(ASH)&&hero.HP*2<=hero.maxHP)power+=4;
        if(kit.active(GLASS)&&round%3==0)power+=5;
        if(kit.style()==TOXIN&&card==0)power+=4*effects.layers();
        if(includeMark&&kit.style()==SHADE&&effects.rounds()>0)power+=attack()*80/100;
        int raw=rules.calculateDamage(power,armor);
        return kit.style()==SUNDER&&effects.rounds()>0?raw*13/10:raw;
    }
    public int damage(int card) {
        if (card == 2) return 0;
        int raw=rawDamage(card);
        return enemy.defending ? Math.max(1, raw/2) : raw;
    }

    private int healing(int roll){
        return kit.bonus(2)+(kit.active(RING)?6:0)+switch(kit.selected(2)){
            case ROAR,RAVEN,PHOENIX -> 18;
            case KEEP,BLIZZARD -> 16;
            case MIASMA -> 15;
            case DRAIN -> roll;
            case RALLY -> 14+defense()/2;
            case SIPHON -> wounded()?26:12;
            case VEIL,SPRING -> 16;
            case FLUX -> 12+(hero.maxMP-hero.mp)/3;
            default -> throw new IllegalStateException("恢复技能槽错误");
        };
    }
    public String healingText(){
        return "恢复 "+healing(0)+(kit.selected(2)==DRAIN?"～"+healing(20):"")+" 生命";
    }
    public int refund(int card){
        if(card==0)return (kit.style()==BLAZE&&effects.rounds()>0?6:0)+(kit.active(SUN)?6:0)+(kit.active(PLUME)?3:0);
        if(card!=2)return 0;
        return (kit.active(GEM)?5:0)+switch(kit.selected(2)){case VEIL->5;case SPRING->4;default->0;};
    }
    private void restoreMana(int amount){
        int actual=Math.min(amount,hero.maxMP-hero.mp);
        hero.mp+=actual;
        if(actual>0)log.add("回蓝  ·  +"+actual);
    }
    public int foodBonus(){return kit.active(SEED)?12:0;}

    public boolean playable(int card) {
        return hero.isAlive() && enemy.isAlive() && (card==0 ||
                ((card==1 || card==2) && hero.HP>10 && hero.mp>=10));
    }

    public int countFood(int type) {
        String name=FOODS.get(type);
        int count=0;
        for (Consumable item:hero.packageList) if (name.equals(item.getName())) count++;
        return count;
    }

    public int useFood(int type) {
        if (!playable(0) || hero.HP>=hero.maxHP) throw new IllegalStateException("当前无法使用道具");
        String name=FOODS.get(type);
        for (int i=0;i<hero.packageList.size();i++) {
            if (!name.equals(hero.packageList.get(i).getName())) continue;
            Consumable item=hero.packageList.remove(i);
            int restored=healAction(item.getNum()+foodBonus());
            if(seal)restoreMana(5);
            log.add("使用"+name+"  ·  恢复 "+restored+" 点生命");
            resolve(3);
            return restored;
        }
        throw new IllegalStateException("背包中没有该道具");
    }

    // 攻击由敌人的 takeDamage 消耗防御。有效的回血行动也占用一回合，即使回血为零。
    private int healAction(int amount) {
        int before=hero.HP;
        hero.heal(amount);
        enemy.defending=false;
        return hero.HP-before;
    }

    // 先按原规则计算整次攻击，避免防御、取整、消耗在追击上再算一次。
    int shadowFollow(int card){
        if(card>=2||kit.style()!=SHADE||effects.rounds()==0)return 0;
        int raw=rawDamage(card,false);
        int first=enemy.defending?Math.max(1,raw/2):raw;
        return first>=enemy.HP?0:damage(card)-first;
    }
    public int play(int card){return play(card,0);}
    int play(int card,int follow) {
        if (!playable(card)) throw new IllegalStateException("不可用的技能");
        int amount=card==2?healing(kit.selected(2)==DRAIN?random.nextInt(21):0):rawDamage(card);
        if (card > 0) {
            hero.mp-=10;
            hero.takeDamage(10);
        }
        String skill = hero.skillList.get(card);
        restoreMana(refund(card));
        if (card == 2) {
            int restored=healAction(amount);
            log.add(skill+"  ·  消耗 10，恢复 " + restored);
            resolve(card);
            return restored;
        }
        int hit=enemy.defending?Math.max(1,amount/2):amount;
        if(follow>0)enemy.defending=false; // hit 已经包含防御减免
        enemy.takeDamage(follow>0?hit-follow:amount);
        log.add(skill + "  ·  造成 " + (hit-follow) + " 点伤害");
        if(kit.active(FLAME))hero.heal(3);
        if(follow==0)resolve(card);
        else lastTick=0;
        return hit-follow;
    }

    void followShadow(int card,int follow){
        enemy.takeDamage(follow);
        log.add("影印  ·  追加 "+follow+" 点伤害");
        resolve(card);
    }

    // 持续伤害发生在玩家行动后、敌方行动前。有效进食也推进状态。
    private void resolve(int card){
        if(foe==DRAGON&&round%3==1&&card==1&&enemy.isAlive()){
            interrupted=true;
            log.add("聚能被打断  ·  吐息削弱");
        }
        effects=effects.action(kit.style(),card);
        lastTick=Math.min(enemy.HP,effects.tick(kit.style()));
        if(lastTick>0){
            enemy.takeDamage(lastTick);
            log.add((kit.style()==TOXIN?"中毒":"灼烧")+"  ·  伤害 "+lastTick);
        }
        if(foe==9&&!enemy.isAlive()&&!revived){
            effects=Effects.NONE;
            revived=true;
            enemy.HP=enemy.maxHP/3;
            log.add("亡灵法师复生  ·  恢复 "+enemy.HP+" 生命");
        }
    }

    public int tickPreview(int card){
        int remaining=enemy.HP-(card<2?damage(card):0);
        return Math.min(Math.max(0,remaining),effects.action(kit.style(),card).tick(kit.style()));
    }
    public int counterPreview(int card){
        int total=(card<2?damage(card):0)+tickPreview(card);
        if(total>=enemy.HP)return foe==9&&!revived?baseThreat():0;
        return effects.action(kit.style(),card).incoming(kit.style(),baseThreat(),boss());
    }
    public String preview(int card){
        if(!playable(card))return hero.mp<10?"蓝量不足":"生命不足";
        int tick=tickPreview(card);
        if((card<2?damage(card):0)+tick>=enemy.HP){
            if(foe==9&&!revived)return "触发复生   ·   反击 "+counterPreview(card);
            return "可击败对手   ·   无反击";
        }
        String result="敌方反击 "+counterPreview(card);
        if(tick>0)return (kit.style()==TOXIN?"中毒":"灼烧")+" −"+tick+"   ·   "+result;
        if(card==2&&kit.style()==RIME)return effects.rounds()==0?"未寒冷，仅恢复生命":boss()?"冰封削弱 60%   ·   "+result:"冻结   ·   跳过敌方行动";
        if(kit.style()==SHADE&&effects.rounds()>0&&card<2)return "引爆影印   ·   "+result;
        return result;
    }
    public String intent() {
        if(foe==QUEEN)return switch(round%3){
            case 1 -> "霜镜";case 2 -> "冰棱";default -> "极寒风暴";
        };
        if(foe==DRAGON)return switch(round%3){
            case 1 -> "聚能";case 2 -> interrupted?"残焰":enemy.skill;default -> "龙噬";
        };
        if(boss())return switch(round%3){
            case 1 -> "蓄力";
            case 2 -> enemy.skill;
            default -> "余火";
        };
        return special ? enemy.skill : "普通攻击";
    }
    boolean guarding(){return (foe==QUEEN||!boss())&&incoming()==0;}
    boolean heavy(){return boss()&&(foe==QUEEN?round%3==0:round%3==2&&!interrupted);}
    String bossNote(){
        if(foe==DRAGON){
            if(round%3==1)return "用攻击技能打断聚能";
            if(round%3==2)return interrupted?"吐息已削弱":"吐息即将爆发";
            return enraged?"龙噬吸血 50%":"龙噬吸血 25%";
        }
        if(foe==QUEEN)return switch(round%3){
            case 1 -> "下回合减伤 50%";case 2 -> "命中扣蓝 "+(enraged?10:5);default -> enraged?"狂怒 · 冰暴强化":"风暴将至";
        };
        return enraged?"狂怒 · 威力 +20%":"首领 · 灰烬钟王";
    }
    String zeroAction(){
        if(effects.frozen()&&!boss())return "冻结";
        if(guarding())return "防御";
        if(boss()&&round%3==1)return intent();
        return effects.shield()>0?"格挡":"减伤";
    }
    public int threat(){return effects.incoming(kit.style(),baseThreat(),boss());}
    private int baseThreat() {
        int hit=incoming();
        if(hit>0&&kit.active(NIGHT))hit=Math.max(1,hit*85/100);
        return hit>0&&round==1&&kit.active(CLOAK)?Math.max(1,hit-5):hit;
    }
    private int incoming() {
        if(boss()){
            if(round%3==1)return 0;
            if(foe==QUEEN){
                int power=round%3==2?enemy.attack:enemy.attack*(enraged?13:11)/10;
                return rules.calculateDamage(power,defense());
            }
            if(foe==DRAGON){
                int strength=round%3==0?90:interrupted?85:enraged?165:145;
                return rules.calculateDamage(enemy.attack*strength/100,defense());
            }
            int power=round%3==2?enemy.attack*3/2:enemy.attack;
            return rules.calculateDamage(enraged?power*6/5:power,defense());
        }
        if(elite()){
            if(foe==6&&special)return 0;
            int damage=rules.calculateDamage(enemy.attack,defense());
            if(foe==7&&special)return 2*damage;
            return foe==8&&enraged?damage*14/10:damage;
        }
        if (!special) return rules.calculateDamage(enemy.attack, defense());
        return switch (foe) {
            case 0 -> rules.calculateDamage((int)(enemy.attack*1.5), defense());
            case 1 -> 2 * rules.calculateDamage(enemy.attack/2, defense());
            case 2 -> 0;
            default -> rules.calculateDamage((int)(enemy.attack*1.8), defense());
        };
    }

    boolean doubleStrike(){return special&&(foe==1||foe==7)&&!(effects.frozen()&&!boss());}
    int firstStrike(){
        int total=threat();
        // 护盾优先挡住第一段，寒冷/装备带来的奇数余量归第二段。
        return Math.max(0,(total+effects.shield())/2-effects.shield());
    }
    public int counter(){return counter(0);}
    int counter(int follow) {
        int hit = threat();
        if(effects.frozen()&&!boss()){
            log.add("冻结  ·  敌人跳过行动");
            return 0;
        }
        if(foe==QUEEN&&round%3==1){
            enemy.defending=true;
            log.add("霜镜  ·  下回合减伤一半");
        }else if(foe==DRAGON&&round%3==1){
            log.add(interrupted?"残焰  ·  吐息已削弱":"魔龙聚能  ·  下回合吐息");
        }else if (boss() && incoming()==0) {
            log.add("钟王蓄力  ·  下回合焚天钟鸣");
        } else if (incoming() == 0) {
            enemy.defending = true;
            log.add("敌人防御  ·  仅下回合减伤一半");
        } else {
            if(effects.shield()>0&&hit<baseThreat()){
                log.add("护盾抵挡 "+(baseThreat()-hit)+"  ·  战意 +8");
                effects=effects.afterBlock();
            }
            if(foe==5)enemy.HP=Math.min(enemy.maxHP,enemy.HP+Math.min(hero.HP,hit)*3/10);
            if(foe==QUEEN&&round%3==2&&hit>0){
                int drain=Math.min(hero.mp,enraged?10:5);
                hero.mp-=drain;
                log.add("冰棱  ·  蓝量 −"+drain);
            }
            if(foe==DRAGON&&round%3==0&&hit>0){
                int gain=Math.min(enemy.maxHP-enemy.HP,Math.min(hero.HP,hit)/(enraged?2:4));
                enemy.HP+=gain;
                if(gain>0)log.add("龙噬  ·  魔龙恢复 "+gain);
            }
            hit-=follow;
            hero.takeDamage(hit);
            log.add("敌方" + intent() + "  ·  失去 " + hit + " 生命");
        }
        return hit;
    }

    public void advance() {
        if (settled) return;
        if(foe==DRAGON&&(round%3!=1||!hero.isAlive()||!enemy.isAlive()))interrupted=false;
        effects=hero.isAlive()&&enemy.isAlive()?effects.endRound():Effects.NONE;
        if (!hero.isAlive()) {
            settled=true;
            taunt=TAUNTS[random.nextInt(TAUNTS.length)];
            log.add(enemy.name+"："+taunt);
            return;
        }
        if (enemy.isAlive()) {
            round++;
            if((boss()||foe==8) && !enraged && enemy.HP*2<=enemy.maxHP){
                enraged=true;
                log.add(switch(foe){
                    case QUEEN -> "女皇狂怒  ·  冰棱扣蓝 10";
                    case DRAGON -> "魔龙狂怒  ·  吐息与吸血强化";
                    case 8 -> "巨像狂怒  ·  伤害提升 40%";
                    default -> "钟王狂怒  ·  招式威力提升 20%";
                });
            }
            special = elite()?eliteSpecial():boss() || random.nextBoolean();
            return;
        }
        settled = true;
        wins++;
        kit.collect(wins,boss());
        gold+=bounty();
        if(elite()){
            eliteLoot=kit.treasure(runSeed^wins*0x5d318bbL);
            if(eliteLoot!=null)kit.grant(eliteLoot,true);
        }
        log.add("胜利  ·  击败" + enemy.name+"  ·  金币 +"+bounty());
        manaRestored=Math.min(hero.maxMP*3/10,hero.maxMP-hero.mp);
        hero.mp+=manaRestored;
        log.add("恢复 "+manaRestored+" 点蓝量");
        if (random.nextInt(100)<30) {
            int type=random.nextInt(FOODS.size());
            drop=new Consumable(FOODS.get(type),(type+1)*10);
            hero.packageList.add(drop);
            log.add("恭喜，获得道具："+drop.getName());
        }
        for(var item:kit.finds())log.add((item.relic()?"遗物":"装备")+"  ·  "+item.title);
        if(!kit.newSkill().isEmpty())log.add("解锁技能  ·  "+kit.newSkill());
    }

    public boolean rewardPending() {
        return settled && hero.isAlive() && wins % 3 == 0 && chosen == null;
    }

    public int restAmount() {
        return Math.min(hero.maxHP * 3 / 10, hero.maxHP - hero.HP);
    }

    public String rewardStatus() {
        if (chosen == Reward.STRENGTH) return "生命上限 +30     攻击 +5     防御 +3";
        if (chosen == Reward.REST) return "休息  ·  恢复 " + recovered + " 点生命";
        if (rewardPending()) return "请选择一项奖励";
        return "再胜 " + (3 - wins % 3) + " 场可选择属性增强或休息";
    }

    public void choose(Reward reward) {
        if (!rewardPending() || reward == null) return;
        chosen = reward;
        if (reward == Reward.STRENGTH) {
            hero.maxHP += 30;
            hero.attack += 5;
            hero.defense += 3;
        } else {
            recovered = restAmount();
            hero.heal(recovered);
        }
        log.add(rewardStatus());
    }

    private static final class BattleRandom extends Random {
        private long state;
        BattleRandom(long seed){state=seed;}
        @Override protected int next(int bits){
            state=(state*0x5DEECE66DL+11)&((1L<<48)-1);
            return (int)(state>>>(48-bits));
        }
    }
    void writeBattle(java.io.DataOutput out)throws java.io.IOException{
        out.writeLong(((BattleRandom)random).state);
        out.writeInt(foe);out.writeInt(enemy.HP);out.writeInt(round);
        out.writeBoolean(special);out.writeBoolean(enemy.defending);out.writeBoolean(enraged);
        out.writeBoolean(settled);out.writeUTF(chosen==null?"":chosen.name());
        out.writeInt(recovered);out.writeInt(manaRestored);
        out.writeInt(drop==null?-1:FOODS.indexOf(drop.getName()));out.writeUTF(taunt);
    }
    void readBattle(java.io.DataInput in)throws java.io.IOException{
        ((BattleRandom)random).state=in.readLong();
        int kind=SaveGame.range(in.readInt(),0,NAMES.length-1),hp=in.readInt();
        int turns=SaveGame.range(in.readInt(),1,10000000);
        boolean intent=in.readBoolean(),guard=in.readBoolean(),rage=in.readBoolean();
        boolean done=in.readBoolean();
        // 胜利页仍显示刚结束的敌人，成长数值取本战开始时的胜场。
        if(done&&hp==0)wins--;
        encounter(kind,intent);
        if(done&&hp==0)wins++;
        enemy.HP=SaveGame.range(hp,0,enemy.maxHP);
        round=turns;enemy.defending=guard;enraged=rage;settled=done;
        special=elite()?eliteSpecial():intent;
        String choice=in.readUTF();chosen=choice.isEmpty()?null:Reward.valueOf(choice);
        recovered=in.readInt();manaRestored=in.readInt();
        int item=SaveGame.range(in.readInt(),-1,4);
        if(item>=0)drop=new Consumable(FOODS.get(item),(item+1)*10);
        taunt=in.readUTF();
        if(done!=(hp==0||hero.HP==0)||chosen!=null&&(!done||wins%3!=0||hp!=0))
            throw new java.io.IOException("战斗状态异常");
    }
}
