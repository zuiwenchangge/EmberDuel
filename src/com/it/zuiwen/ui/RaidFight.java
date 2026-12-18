package com.it.zuiwen.ui;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;
import java.util.StringJoiner;

/** 只操作本战的牌号副本。牌组中的实体牌始终保留原来的编号和归属。 */
final class RaidFight implements Serializable, Cloneable {
    private static final long serialVersionUID = 1L;
    final int job, maxHp, foe;
    private final int floor;
    int hp, enemyHp, enemyMax, enemyShield, shield, round = 1, energy = 3;
    ArrayList<Integer> hand = new ArrayList<>(), draw = new ArrayList<>();
    ArrayList<Integer> discard = new ArrayList<>(), exhaust = new ArrayList<>();
    private Random rng;
    int forgeDamage,relics,blessing;
    private boolean mirrored;
    int fury,charge,blades,volts,stars;
    private int forms;
    private boolean empowered(int id){return (forms & (1<<(id-33)))!=0;}
    private void gainShield(int amount){
        shield+=amount;
        if(job==0&&!talent){shield+=2;talent=true;}
    }
    private void lightning(int amount){
        volts+=amount;
        if(volts<3)return;
        volts-=3;
        if(empowered(52))shield+=4;
        landed(empowered(52)?16:10);
    }
    private boolean has(int id){return (relics&(1<<id))!=0;}
    private int poisonCap(){return has(3)?30:20;}
    private boolean copyable(int code){
        if(code%100>=33)return RaidCards.cost(code)==1&&code%100!=38;
        return switch(code%100){case 2,3,6,7,10,14,15,18,19,22,23,27,30,31,32->true;default->false;};
    }
    void restoreAfterFall(int life,boolean ended){
        hp=life;
        if(rival!=null)rival.enemyHp=hp;
        if(ended&&enemyHp>0){
            decay();renew(5);
            if(rival!=null){
                rival.renew(5);plan=RivalPlan.choose(rival);
            }
        }
    }
    private boolean sword, revived, weakened;
    boolean revived(){return revived;}
    private boolean[] powers = new boolean[29];
    int sunder, mark, poison, burn, cold;
    boolean frozen;
    private boolean immune, mirrorShield, reflect;
    private boolean talent, spread, refunded, banner, twin, ignited;
    private int played, attacks;
    // 每段结算后仅记录生命和护盾，不把演出写入存档，也不重放出牌逻辑。
    record Impact(int hp,int enemyHp,int shield,int enemyShield) {
        Impact reversed(){return new Impact(enemyHp,hp,enemyShield,shield);}
    }
    transient ArrayList<Impact> impacts;
    private void recordHit(){
        if(impacts==null)impacts=new ArrayList<>();
        impacts.add(new Impact(hp,enemyHp,shield,enemyShield));
    }
    private boolean landed(int damage){
        boolean stop=hurt(damage);
        recordHit();
        return stop;
    }
    // 双方各自持有自己的牌堆、天赋和施加在对方身上的状态。只在换边时交换生命和盾。
    RaidFight rival;
    private int[] plan;
    private boolean chilled,rich;
    private int returnDamage;
    boolean escaped,dummy;
    transient int damageDealt;
    String history="";
    void pair(RaidFight other,boolean valuable){
        rival=other;rich=valuable;
        enemyHp=other.hp;enemyMax=other.maxHp;enemyShield=other.shield;
        other.enemyMax=maxHp;other.enemyHp=hp;other.enemyShield=shield;
        plan=RivalPlan.choose(other);
    }

    RaidFight(int job, int hp, int foe, int floor, int[] deck, long seed, boolean sword, boolean armor) {
        this(job,hp,foe,floor,deck,seed,sword,armor,new int[]{100,85,80}[job]);
    }

    RaidFight(int job, int hp, int foe, int floor, int[] deck, long seed, boolean sword, boolean armor, int maxHp) {
        this.job = job;
        this.foe = foe;
        this.floor = floor;
        this.hp = hp;
        this.maxHp = maxHp;
        this.sword = sword;
        shield = armor ? 4 : 0;
        enemyMax = enemyHp = switch (foe) {
            case 0,1,2,3 -> new int[]{32,28,36,30}[foe] + (floor-1)*3/2;
            case Duel.BOSS -> 132;
            case Duel.QUEEN -> 144;
            case Duel.DRAGON -> 160;
            case 5,6,7,8,9 -> new int[]{58,65,55,62,55}[foe-5] + floor-1;
            default -> throw new IllegalArgumentException("未知敌人");
        };
        rng = new Random(seed);
        for (int code : deck) draw.add(code);
        Collections.shuffle(draw, rng);
        drawCards(5);
    }

    private void drawCards(int n) {
        while (n-- > 0 && hand.size() < 10) {
            if (draw.isEmpty()) {
                if (discard.isEmpty()) break;
                draw.addAll(discard);
                discard.clear();
                Collections.shuffle(draw, rng);
            }
            hand.add(draw.remove(draw.size()-1));
        }
    }

    private String blocked(int i) {
        if (hp <= 0 || enemyHp <= 0) return "战斗已结束";
        if(rival!=null&&rival.frozen)return "已冻结，请结束回合";
        if (i < 0 || i >= hand.size()) return "请选择手牌";
        int code = hand.get(i), id = code%100;
        if (id==29) return "厄运占据手牌，本回合结束时弃置";
        if ((id<powers.length&&powers[id])||(id>=33&&empowered(id))) return "同名能力已生效";
        if (id == 11 && spread) return "本回合已扩散";
        if ((id == 11 || id == 12) && poison == 0) return "目标尚未中毒";
        if (energy < RaidCards.cost(code)) return "能量不足";
        return "";
    }

    boolean playable(int i) {
        return blocked(i).isEmpty();
    }

    void play(int i) {
        if (!playable(i)) return;
        impacts=null;
        int code = hand.remove(i);
        energy -= RaidCards.cost(code);
        played++;
        if(played==2&&empowered(44)){energy++;drawCards(1);}
        boolean wasRevived=revived;
        resolve(code);
        if(wasRevived==revived&&has(5)&&!mirrored&&copyable(code)&&hp>0&&enemyHp>0){
            mirrored=true;resolve(code);
        }
        if (RaidCards.grade(code) == 4 || code%100 == 26 || code%100 == 27 || code%100>=57) exhaust.add(code);
        else discard.add(code);
    }

    private void resolve(int code) {
        int id = code%100, n = RaidCards.base(code);
        boolean armored = sunder > 0;
        int hit = switch (id) {
            case 0,2,3,10,14,15,18,19,22,27,30,31,32,33,39,41,42,43,45,47,49,51,53 -> n;
            case 35 -> n+fury*3;
            case 55 -> n+stars*5;
            case 4 -> n + (armored ? 6 : 0);
            case 7 -> n + Math.min(15,shield);
            case 12 -> 4*poison;
            case 16 -> n + (enemyHp*2 <= enemyMax ? 10 : 0);
            case 20 -> n + 5*burn;
            case 24 -> n + (cold > 0 || frozen ? 10 : 0);
            default -> 0;
        };
        boolean detonate = hit > 0 && mark > 0;
        if (hit > 0) {
            attacks++;
            int repeats=switch(id){
                case 42->played>=2?1:0;
                case 43->played>=3?2:0;
                case 47->blades;
                default->0;
            };
            if(id==35)fury=0;
            if(id==47)blades=0;
            if(id==55)stars=0;
            hit+=charge*(id==39?2:1);
            charge=0;
            if (sword) {
                hit += 2+forgeDamage;
                sword = false;
            }
            if (direct(hit)) return;
            if (detonate) {
                mark = 0;
                if (direct(8)) return;
            }
            for(int j=0;j<repeats;j++)if(direct(id==47?4:n))return;
        }
        switch (id) {
            case 33 -> fury=Math.min(6,fury+2);
            case 34 -> gainShield(n+fury);
            case 36,40,44,48,52,56 -> forms|=1<<(id-33);
            case 37 -> {gainShield(n);charge+=4;}
            case 38 -> {charge+=n;drawCards(1);}
            case 41 -> {if(played==1)drawCards(1);}
            case 45,46 -> {if(id==46)gainShield(n);blades=Math.min(6,blades+2);}
            case 49,50,51 -> {if(id==50)gainShield(n);lightning(id-48);}
            case 53,54 -> {if(id==54)gainShield(n);stars=Math.min(5,stars+id-52);}
            case 57 -> {gainShield(n);drawCards(1);}
            case 58 -> {gainShield(n);energy++;}
            case 59 -> {energy++;drawCards(1);}
            case 2 -> sunder = 2;
            case 3 -> { if (armored) drawCards(1); }
            case 4 -> sunder = 0;
            case 5,9,13,17,21,25 -> powers[id] = true;
            case 1,6,23,30 -> {
                gainShield(id==30?5:n);
                if (id == 23 && cold > 0 && !immune && !frozen) {
                    cold = 0;
                    frozen = true;
                    mirrorShield = powers[25];
                }
            }
            case 8 -> reflect = true;
            case 10 -> poison = Math.min(poisonCap(), poison+2);
            case 11 -> {
                poison = Math.min(poisonCap(), poison*2);
                spread = true;
            }
            case 12 -> poison = 0;
            case 14 -> mark = 2;
            case 15 -> {
                if (detonate && !refunded) {
                    energy++;
                    refunded = true;
                }
            }
            case 18,32 -> burn = 2;
            case 31 -> poison=Math.min(poisonCap(),poison+3);
            case 19 -> { if (burn > 0 && landed(4)) return; }
            case 20 -> burn = 0;
            case 22 -> cold = 2;
            case 26,27 -> hp = Math.min(maxHp, hp + (id == 26 ? 6 : 3));
            case 28 -> drawCards(2);
        }
        if (hit > 0 && armored && powers[5] && !banner) {
            energy = Math.min(6, energy+1);
            banner = true;
        }
        if (detonate && powers[17] && !twin) {
            mark = 2;
            twin = true;
        }
        if ((id==18||id==32) && powers[21] && !ignited) {
            ignited = true;
            if (landed(4)) return;
        }
        if (!talent && (job == 1 && played == 3 ||
                job == 2 && RaidCards.job(code) == job && RaidCards.cost(code) >= 2)) {
            drawCards(1);
            talent = true;
        }
    }

    private boolean direct(int hit) {
        if(has(6))hit=hit*14/10;
        if (sunder > 0) hit = hit*13/10;
        if(chilled)hit=hit*7/10;
        if (foe == Duel.QUEEN && round%3 == 2) hit /= 2;
        int absorbed = Math.min(enemyShield, hit);
        enemyShield -= absorbed;
        if(returnDamage>0){
            int reflected=Math.min(returnDamage,absorbed);
            returnDamage-=reflected;hp=Math.max(0,hp-reflected);
        }
        return landed(hit-absorbed)||hp<=0;
    }

    // 归零立刻中止本次行动，包括同一张牌后面的命中和附加效果。
    private boolean hurt(int damage) {
        damageDealt+=Math.min(enemyHp,damage);
        enemyHp = Math.max(0, enemyHp-damage);
        if (enemyHp > 0) return false;
        if (foe == 9 && !revived) {
            revived = true;
            enemyHp = enemyMax/3;
            sunder = mark = poison = burn = cold = 0;
            frozen = false;
        }
        return true;
    }

    private int tick() {
        return poison + (burn > 0 ? 4 : 0);
    }

    // 假设玩家立即结束回合。巨像可能因毒或灼烧而在行动前进入狂怒。
    int attack() {
        if(dummy)return 0;
        if(rival!=null)return frozen||plan.length==0?0:RivalPlan.pressure(plan);
        if (frozen && !Duel.isBoss(foe)) return 0;
        int bonus = (floor-1)/4;
        int hit = switch (foe) {
            case 0 -> (round%3 == 0 ? 9 : 6) + bonus;
            case 1 -> 7 + bonus;
            case 2 -> round%3 == 2 ? 0 : 5 + bonus;
            case 3 -> (round%2 == 0 ? 9 : 6) + bonus;
            case 5 -> 8 + bonus;
            case 6 -> round%3 == 0 ? 0 : 10 + bonus;
            case 7 -> (9 + bonus)*(round%4 == 0 ? 2 : 1);
            case 8 -> (9 + bonus)*((enemyHp-tick())*2 <= enemyMax ? 14 : 10)/10;
            case 9 -> 8 + bonus;
            case Duel.BOSS -> round%3 == 1 ? 0 : round%3 == 2 ? 24 : 13;
            case Duel.QUEEN -> round%3 == 1 ? 0 : round%3 == 2 ? 14 : 20;
            case Duel.DRAGON -> round%3 == 1 ? 0 : round%3 == 2 ? (weakened ? 12 : 28) : 15;
            default -> throw new IllegalStateException();
        };
        return frozen ? hit*4/10 : cold > 0 ? hit*7/10 : hit;
    }

    boolean doubleStrike(){
        return rival==null&&(foe==1||foe==7&&round%4==0)&&attack()>0&&enemyHp>tick();
    }

    int incoming() {
        return enemyHp <= tick() ? 0 : Math.max(0, attack()-shield);
    }

    void end() {
        if (enemyHp <= 0 || hp <= 0) return;
        impacts=null;
        if(rival!=null){exchange();return;}
        discard.addAll(hand);hand.clear();
        int hit = attack();
        boolean drawLess = false;
        enemyShield = 0;
        if (!hurt(poison) && !hurt(burn > 0 ? 4 : 0) && (!frozen || Duel.isBoss(foe))) {
            if (foe == Duel.DRAGON && round%3 == 1) weakened = attacks >= 2;
            if (foe == 2 && round%3 == 2) enemyShield = 5;
            if (foe == 6 && round%3 == 0) enemyShield = 10;
            int count=doubleStrike()?2:1, reflected=0;
            for(int i=0;i<count&&enemyHp>0;i++){
                // 先算整次减伤再分段，奇数余量放在第二击。反震上限仍按整轮计算。
                int power=i==0?hit/count:hit-hit/count;
                int blocked=Math.min(shield,power);
                shield-=blocked;
                int loss=power-blocked;
                hp=Math.max(0,hp-loss);
                if(hp>0){
                    if(foe==5)enemyHp=Math.min(enemyMax,enemyHp+loss*3/10);
                    if(foe==Duel.DRAGON&&round%3==0)enemyHp=Math.min(enemyMax,enemyHp+loss/4);
                    drawLess=foe==Duel.QUEEN&&round%3==2&&loss>0;
                    if(reflect){
                        int amount=Math.min(18-reflected,blocked);
                        reflected+=amount;
                        hurt(amount);
                    }
                }
                if(hit>0)recordHit();
                if(hp==0)return;
            }
        }
        if (enemyHp <= 0) return;
        decay();
        renew(drawLess?4:5);
    }
    private void decay(){
        if (poison > 0 && !powers[13]) poison--;
        if (sunder > 0) sunder--;
        if (cold > 0) cold--;
        if (mark > 0) mark--;
        if (burn > 0) burn--;
        immune = frozen;
        frozen = false;
    }
    private void renew(int cards){
        discard.addAll(hand);hand.clear();
        shield = powers[9] ? Math.min(12, shield/2) : 0;
        if (mirrorShield) shield += 8;
        mirrorShield = talent = spread = refunded = banner = twin = ignited = reflect = false;
        played = attacks = 0;
        round++;
        mirrored=false;
        energy = 3;
        if(empowered(36)){fury=Math.min(6,fury+2);shield+=3;}
        if(empowered(40))charge+=6;
        if(empowered(48))blades=Math.min(6,blades+2);
        if(empowered(56)){stars=Math.min(5,stars+1);shield+=stars*2;}
        drawCards(cards);
    }

    // 意图也执行同一套手牌顺序，才能把影印追加、镜像和被格挡的段数一起计入。
    private void playPlan(RaidFight ai){
        ai.hp=enemyHp;ai.enemyHp=hp;ai.enemyShield=shield;
        ai.shield=ai.powers[9]?Math.min(12,enemyShield/2):0;
        if(ai.mirrorShield)ai.shield+=8;
        ai.mirrorShield=ai.reflect=false;
        ai.chilled=cold>0;
        ai.returnDamage=reflect?18:0;
        StringJoiner playedNames=new StringJoiner("  ›  ");
        if(frozen)playedNames.add("冻结 · 跳过行动");
        else for(int code:plan){
            int slot=ai.hand.indexOf(code);
            if(!ai.playable(slot))continue;
            ai.play(slot);playedNames.add(RaidCards.name(code));
            if(ai.impacts!=null){
                if(impacts==null)impacts=new ArrayList<>();
                for(Impact impact:ai.impacts)impacts.add(impact.reversed());
            }
            if(ai.hp<=0||ai.enemyHp<=0)break;
        }
        history=playedNames.length()==0?"保留体力":playedNames.toString();
    }
    private void exchange(){
        RaidFight ai=rival;
        ai.decay();
        if(hurt(tick()))return;
        if(plan.length==0&&!frozen){escaped=true;return;}
        playPlan(ai);
        hp=ai.enemyHp;shield=ai.enemyShield;enemyHp=ai.hp;enemyShield=ai.shield;
        if(hp<=0||enemyHp<=0)return;
        ai.hurt(ai.tick());
        hp=ai.enemyHp;
        if(hp<=0)return;
        decay();
        chilled=ai.cold>0;returnDamage=ai.reflect?18:0;
        renew(5);
        // 对手的防御保留到玩家本回合结束。手牌和能量预先准备，意图随存档固定。
        boolean reflectNext=ai.reflect,mirrorNext=ai.mirrorShield;
        ai.renew(5);
        ai.reflect=reflectNext;ai.mirrorShield=mirrorNext;
        ai.shield=enemyShield;ai.enemyShield=shield;ai.returnDamage=0;
        ai.chilled=cold>0;
        plan=(enemyHp*4<=enemyMax||rich&&round>=4)?new int[0]:RivalPlan.choose(ai);
    }

    String intent() {
        if(dummy)return "静止 · 承伤0";
        if(rival!=null){
            if(frozen)return "冻结 · 跳过行动";
            var view=simulation();
            var ai=rival.simulation();
            ai.decay();
            if(!view.hurt(tick()))view.playPlan(ai);
            int hits=view.impacts==null?0:view.impacts.size();
            return RivalPlan.intent(plan,hits);
        }
        if (enemyHp <= tick()) return foe == 9 && !revived ? "回合末复生 · 承伤0" : "回合末击败 · 承伤0";
        if (frozen && !Duel.isBoss(foe)) return "冻结 · 跳过行动 · 承伤0";
        int phase = round%3;
        String action = switch (foe) {
            case 0 -> phase == 0 ? "猛击" : "攻击";
            case 1 -> "速攻";
            case 2 -> phase == 2 ? "防御+5盾" : "重击";
            case 3 -> "火球";
            case 5 -> "吸血30%";
            case 6 -> phase == 0 ? "防御+10盾" : "符石重击";
            case 7 -> round%4 == 3 ? "下轮双击" : round%4 == 0 ? "致命双刃" : "突袭";
            case 8 -> (enemyHp-tick())*2 <= enemyMax ? "狂怒" : "半血狂怒";
            case 9 -> revived ? "冥火" : "冥火·可复生";
            case Duel.BOSS -> phase == 1 ? "蓄力·下轮钟鸣24" : phase == 2 ? "焚天钟鸣" : "余火";
            case Duel.QUEEN -> phase == 1 ? "霜镜·下轮直伤减半" : phase == 2 ? "冰棱·受伤少抽1" : "极寒风暴";
            case Duel.DRAGON -> phase == 1 ? "聚能·直伤牌" + Math.min(2,attacks) + "/2削弱吐息" :
                    phase == 2 ? (weakened ? "残焰" : "蚀月吐息") : "龙噬·吸血";
            default -> throw new IllegalStateException();
        };
        String damage=doubleStrike()?Combo.pair(attack()):String.valueOf(attack());
        return action + (attack() == 0 ? "" : " " + damage) + " · 承伤" + incoming();
    }

    // 状态跟随施加方存储，绘制时分别归到承受方和自身。
    record Effect(String symbol,String name,int count,String detail){}
    java.util.List<Effect> effects(boolean enemy){
        var list=new ArrayList<Effect>();
        RaidFight source=enemy?this:rival,owner=enemy?rival:this;
        if(source!=null)source.negative(list);
        if(owner!=null)owner.positive(list);
        return list;
    }
    private void negative(ArrayList<Effect> out){
        if(foe==Duel.QUEEN&&round%3==2)out.add(new Effect("mirror","霜镜",0,"本回合受到的直接伤害减半。"));
        if(sunder>0)out.add(new Effect("broken","破甲",sunder,"受到的直接伤害提高 30%，剩余 "+sunder+" 回合。"));
        if(mark>0)out.add(new Effect("mark","影印",mark,"下次受到直接伤害时追加 8 点基础伤害，剩余 "+mark+" 回合。"));
        if(poison>0)out.add(new Effect("poison","中毒",poison,"回合结束时失去 "+poison+" 点生命，"+(powers[13]?"层数不衰减。":"随后减少 1 层。")));
        if(burn>0)out.add(new Effect("fire","灼烧",burn,"每回合结束时失去 4 点生命，剩余 "+burn+" 回合。"));
        if(cold>0)out.add(new Effect("frost","寒冷",cold,"直接伤害降低 30%，剩余 "+cold+" 回合。"));
        if(frozen)out.add(new Effect("ice","冻结",0,Duel.isBoss(foe)?"首领攻击伤害降低 60%。":"本回合无法行动。"));
        if(immune)out.add(new Effect("ward","免冻",0,"本回合无法再次被冻结。"));
    }
    private void positive(ArrayList<Effect> out){
        if(fury>0)out.add(new Effect("fire","怒气",fury,"最多6点。狮心按怒气加盾，碎岳消耗全部怒气。"));
        if(charge>0)out.add(new Effect("sword","蓄势",charge,"下次攻击消耗全部蓄势，首段增加等量伤害。"));
        if(blades>0)out.add(new Effect("double","飞刃",blades,"最多6枚。骤雨会掷出所有飞刃，每枚造成4点伤害。"));
        if(volts>0)out.add(new Effect("star","电荷",volts,"集满3层后放电，伤害穿透护盾。"));
        if(stars>0)out.add(new Effect("star","星轨",stars,"最多5颗。流星雨消耗所有星，每颗追加5点伤害。"));
        if(played>0&&hand.stream().anyMatch(c->c%100>=41&&c%100<=43))
            out.add(new Effect("double","连击",played,"已打出的牌数。双燕从第2张起触发，千袭从第3张起触发。"));
        for(int id=36;id<=56;id+=4)if(empowered(id))out.add(new Effect("flag",RaidCards.name(id),0,RaidCards.desc(id)));
        if(has(5))out.add(new Effect("mirror",mirrored?"镜像已用":"镜像就绪",0,RaidKit.EFFECT[5]));
        if(has(6))out.add(new Effect("sword","深渊契约",0,RaidKit.EFFECT[6]));
        if(blessing>0)out.add(new Effect("star","命运之轮",0,"本场开局"+new String[]{"","获得 12 点护盾","获得 2 点能量","恢复 12 点生命"}[blessing]+"。"));
        if(sword)out.add(new Effect("sword","首击",2+forgeDamage,"首次直接攻击的基础伤害提高 "+(2+forgeDamage)+" 点。"));
        if(reflect)out.add(new Effect("reflect","反震",0,RaidCards.desc(8)));
        if(mirrorShield)out.add(new Effect("guard","霜镜护盾",8,"下回合开始时获得 8 点护盾。"));
        for(int i=0;i<powers.length;i++)if(powers[i]){
            String symbol=switch(i){
                case 5 -> "flag";case 9 -> "guard";case 13 -> "poison";
                case 17 -> "mark";case 21 -> "fire";default -> "frost";
            };
            out.add(new Effect(symbol,RaidCards.name(i),0,RaidCards.desc(i)));
        }
    }
    // 在独立副本上模拟回合结束，含对手出牌、反震、状态伤害和中途死亡。
    int projectedLoss(){
        var copy=simulation();
        if(rival!=null)copy.rival=rival.simulation();
        copy.end();
        return Math.max(0,hp-copy.hp);
    }

    // 预览只需抽到的张数。使用独立随机源，复制所有可变容器，复用实际出牌规则。
    RaidFight simulation() {
        try {
            RaidFight f = (RaidFight)super.clone();
            f.impacts=null;
            f.hand = new ArrayList<>(hand);
            f.draw = new ArrayList<>(draw);
            f.discard = new ArrayList<>(discard);
            f.exhaust = new ArrayList<>(exhaust);
            f.powers = powers.clone();
            f.rng = new Random(0);
            return f;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }

    String preview(int i) {
        if (!playable(i)) return blocked(i);
        RaidFight f = simulation();
        f.play(i);
        return preview(i,f);
    }
    String preview(int i,RaidFight f) {
        if(f.hp==0)return "将受到致命反震";
        if (f.enemyHp == 0) return "击败对手 · 无反击";
        if (f.revived != revived) return "触发复生 · 敌方剩" + f.enemyHp + "生命";
        StringJoiner s = new StringJoiner(" · ");
        if(f.impacts!=null&&f.impacts.size()>1){
            StringJoiner parts=new StringJoiner(" + ");
            int prev=enemyHp;
            for(Impact impact:f.impacts){
                parts.add(String.valueOf(prev-impact.enemyHp()));
                prev=impact.enemyHp();
            }
            s.add("造成"+parts+"点伤害");
        }else if (f.enemyHp < enemyHp) s.add("造成"+(enemyHp-f.enemyHp)+"点伤害");
        if (f.enemyShield < enemyShield) s.add("击破"+(enemyShield-f.enemyShield)+"点护盾");
        if (f.shield > shield) s.add("获得"+(f.shield-shield)+"点护盾");
        if (f.hp > hp) s.add("恢复"+(f.hp-hp)+"点生命");
        if(f.fury!=fury)s.add("怒气 "+f.fury);
        if(f.charge!=charge)s.add("蓄势 "+f.charge);
        if(f.blades!=blades)s.add("飞刃 "+f.blades);
        if(f.volts!=volts)s.add("电荷 "+f.volts+"/3");
        if(f.stars!=stars)s.add("星轨 "+f.stars);
        if (f.poison > poison) s.add("中毒增至"+f.poison+"层");
        if (f.frozen && !frozen) s.add(Duel.isBoss(foe) ? "冻结减伤60%" : "冻结");
        if (f.hand.size() >= hand.size()) s.add("抽"+(f.hand.size()-hand.size()+1)+"张牌");
        int refund = f.energy-energy+RaidCards.cost(hand.get(i));
        if (refund > 0) s.add("恢复"+refund+"点能量");
        if (f.tick() > 0) s.add("回合结束时造成"+f.tick()+"点伤害");
        return rival!=null?s.add("对方意图 "+f.intent()).toString():s.add("预计受到"+(f.reflect?f.projectedLoss():f.incoming())+"点伤害").toString();
    }
}
