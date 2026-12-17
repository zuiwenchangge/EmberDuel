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
    int forgeDamage;
    private boolean sword, revived, weakened;
    private boolean[] powers = new boolean[29];
    int sunder, mark, poison, burn, cold;
    boolean frozen;
    private boolean immune, mirrorShield, reflect;
    private boolean talent, spread, refunded, banner, twin, ignited;
    private int played, attacks;
    // 双方各自持有自己的牌堆、天赋和施加在对方身上的状态。只在换边时交换生命和盾。
    RaidFight rival;
    private int[] plan;
    private boolean chilled,rich;
    private int returnDamage;
    boolean escaped;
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
        if (id<powers.length&&powers[id]) return "同名能力已生效";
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
        int code = hand.remove(i);
        energy -= RaidCards.cost(code);
        played++;
        resolve(code);
        if (RaidCards.grade(code) == 4 || code%100 == 26 || code%100 == 27) exhaust.add(code);
        else discard.add(code);
    }

    private void resolve(int code) {
        int id = code%100, n = RaidCards.base(code);
        boolean armored = sunder > 0;
        int hit = switch (id) {
            case 0,2,3,10,14,15,18,19,22,27,30,31,32 -> n;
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
            if (sword) {
                hit += 2+forgeDamage;
                sword = false;
            }
            if (direct(hit)) return;
            if (detonate) {
                mark = 0;
                if (direct(8)) return;
            }
        }
        switch (id) {
            case 2 -> sunder = 2;
            case 3 -> { if (armored) drawCards(1); }
            case 4 -> sunder = 0;
            case 5,9,13,17,21,25 -> powers[id] = true;
            case 1,6,23,30 -> {
                shield += id==30?5:n;
                if (id == 23 && cold > 0 && !immune && !frozen) {
                    cold = 0;
                    frozen = true;
                    mirrorShield = powers[25];
                }
                if (job == 0 && !talent) {
                    shield += 2;
                    talent = true;
                }
            }
            case 8 -> reflect = true;
            case 10 -> poison = Math.min(20, poison+2);
            case 11 -> {
                poison = Math.min(20, poison*2);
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
            case 31 -> poison=Math.min(20,poison+3);
            case 19 -> { if (burn > 0 && hurt(4)) return; }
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
            if (hurt(4)) return;
        }
        if (!talent && (job == 1 && played == 3 ||
                job == 2 && RaidCards.job(code) == job && RaidCards.cost(code) >= 2)) {
            drawCards(1);
            talent = true;
        }
    }

    private boolean direct(int hit) {
        if (sunder > 0) hit = hit*13/10;
        if(chilled)hit=hit*7/10;
        if (foe == Duel.QUEEN && round%3 == 2) hit /= 2;
        int absorbed = Math.min(enemyShield, hit);
        enemyShield -= absorbed;
        if(returnDamage>0){
            int reflected=Math.min(returnDamage,absorbed);
            returnDamage-=reflected;hp=Math.max(0,hp-reflected);
        }
        return hurt(hit-absorbed);
    }

    // 归零立刻中止本次行动，包括同一张牌后面的命中和附加效果。
    private boolean hurt(int damage) {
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

    int incoming() {
        return enemyHp <= tick() ? 0 : Math.max(0, attack()-shield);
    }

    void end() {
        if (enemyHp <= 0 || hp <= 0) return;
        if(rival!=null){exchange();return;}
        int hit = attack();
        boolean drawLess = false;
        enemyShield = 0;
        if (!hurt(poison) && !hurt(burn > 0 ? 4 : 0) && (!frozen || Duel.isBoss(foe))) {
            if (foe == Duel.DRAGON && round%3 == 1) weakened = attacks >= 2;
            if (foe == 2 && round%3 == 2) enemyShield = 5;
            if (foe == 6 && round%3 == 0) enemyShield = 10;
            int blocked = Math.min(shield,hit);
            shield -= blocked;
            int loss = hit - blocked;
            hp = Math.max(0,hp-loss);
            if (hp == 0) return;
            if (foe == 5) enemyHp = Math.min(enemyMax,enemyHp+loss*3/10);
            if (foe == Duel.DRAGON && round%3 == 0) enemyHp = Math.min(enemyMax,enemyHp+loss/4);
            drawLess = foe == Duel.QUEEN && round%3 == 2 && loss > 0;
            if (reflect) hurt(Math.min(18,blocked));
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
        energy = 3;
        drawCards(cards);
    }

    private void exchange(){
        RaidFight ai=rival;
        ai.decay();
        if(hurt(tick()))return;
        if(plan.length==0&&!frozen){escaped=true;return;}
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
            if(ai.hp<=0||ai.enemyHp<=0)break;
        }
        history=playedNames.length()==0?"保留体力":playedNames.toString();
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
        if(rival!=null)return frozen?"冻结 · 跳过行动":RivalPlan.intent(plan);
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
        return action + (attack() == 0 ? "" : " " + attack()) + " · 承伤" + incoming();
    }

    String status() {
        StringJoiner s = new StringJoiner(" ");
        if (enemyShield > 0) s.add("盾"+enemyShield);
        if (foe == Duel.QUEEN && round%3 == 2) s.add("直伤减半");
        if (sunder > 0) s.add("破甲"+sunder);
        if (mark > 0) s.add("影印"+mark);
        if (poison > 0) s.add("毒"+poison);
        if (burn > 0) s.add("灼烧"+burn);
        if (cold > 0) s.add("寒冷"+cold);
        if (frozen) s.add(Duel.isBoss(foe) ? "冻结减伤60%" : "冻结");
        if (immune) s.add("免冻");
        return s.toString();
    }

    String powers() {
        StringJoiner s = new StringJoiner(" ");
        if(rival!=null&&!rival.status().isEmpty())s.add(rival.status().replaceFirst("^盾[0-9]+ *",""));
        if (sword) s.add("首击+"+(2+forgeDamage));
        if (reflect) s.add("反震");
        if (mirrorShield) s.add("下轮+8盾");
        for (int i=0; i<powers.length; i++) if (powers[i]) s.add(RaidCards.name(i));
        return s.toString();
    }

    // 预览只需抽到的张数。使用独立随机源，复制所有可变容器，复用实际出牌规则。
    RaidFight simulation() {
        try {
            RaidFight f = (RaidFight)super.clone();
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
        if (f.enemyHp == 0) return "击败对手 · 无反击";
        if (f.revived != revived) return "触发复生 · 敌方剩" + f.enemyHp + "生命";
        StringJoiner s = new StringJoiner(" · ");
        if (f.enemyHp < enemyHp) s.add("造成"+(enemyHp-f.enemyHp)+"点伤害");
        if (f.enemyShield < enemyShield) s.add("击破"+(enemyShield-f.enemyShield)+"点护盾");
        if (f.shield > shield) s.add("获得"+(f.shield-shield)+"点护盾");
        if (f.hp > hp) s.add("恢复"+(f.hp-hp)+"点生命");
        if (f.poison > poison) s.add("中毒增至"+f.poison+"层");
        if (f.frozen && !frozen) s.add(Duel.isBoss(foe) ? "冻结减伤60%" : "冻结");
        if (f.hand.size() >= hand.size()) s.add("抽"+(f.hand.size()-hand.size()+1)+"张牌");
        int refund = f.energy-energy+RaidCards.cost(hand.get(i));
        if (refund > 0) s.add("恢复"+refund+"点能量");
        if (f.tick() > 0) s.add("回合结束时造成"+f.tick()+"点伤害");
        return rival!=null?s.add("对方意图 "+f.intent()).toString():s.add("预计受到"+f.incoming()+"点伤害").toString();
    }
}
