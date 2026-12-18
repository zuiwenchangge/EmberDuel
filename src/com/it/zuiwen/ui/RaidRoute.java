package com.it.zuiwen.ui;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Random;

/** 远征路线和未离开的房间。只在执行动作时消耗随机数，重绘、预览不改变奖励。 */
final class RaidRoute implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final String GROUP = "探索";
    final Raid r;
    final int[] path = new int[21];
    private final String[][] rooms = new String[21][];
    private final int[][] edges = new int[21][];
    private boolean deep,duel,echoUsed,hiddenWon,bonusUsed;
    boolean hidden,stoneTaken;
    boolean bonusSearch(){return !bonusUsed&&r.city.has(5,r.map);}
    boolean abyss(){return deep;}
    int lastFloor(){return deep?20:15;}
    RaidItem found(){return loot.isEmpty()?null:loot.get(0);}
    int remaining(){return loot.size();}
    RaidItem find(int index){return loot.get(index);}
    RaidZone zone;
    private int explored;
    boolean canExplore(){
        return r.active&&choosing()&&floor%5==0&&floor<=15&&(floor<15||deep)&&(explored&(1<<(floor/5)))==0;
    }
    void explore(){
        if(!canExplore())throw new IllegalStateException("当前不可进入区域");
        explored|=1<<(floor/5);
        zone=new RaidZone(this);title="区域探索";
    }
    void leaveZone(){zone=null;onward();}
    boolean searching(){return zone!=null&&!loot.isEmpty()||title.equals("物资")||title.equals("锁门");}
    int searchedCount(){return Integer.bitCount(searched);}
    int freeSearches(){return Math.max(0,3-searchedCount());}
    String container="";
    int floor, threat;
    String danger(){
        if(r.kit.clock>=0)return r.kit.clock>0?"倒计时 "+r.kit.clock:"侵蚀";
        return new String[]{"平静","警戒","危险","封锁","极危","降临"}[Math.min(5,threat/20)];
    }
    void raise(int delta){
        threat=Math.min(100,threat+delta);
        if(threat>=100&&r.kit.clock<0)r.kit.clock=5;
    }
    boolean stepDanger(){
        if(r.kit.clock<0)return true;
        if(r.kit.clock>0){r.kit.clock--;return true;}
        return r.suffer(6);
    }
    String warning(){
        if(r.kit.clock>=0)return "深渊降临 · "+(r.kit.clock>0?"剩余 "+r.kit.clock+" 步":"每步失去 6 生命")
             +(deep?" · 深渊内须击败最终首领":" · 按 K 放弃本局金币紧急撤离");
        return switch(threat/20){
            case 4->"极危 · 强化追猎者出现，传送阵封锁";
            case 3->"封锁 · 付费传送阵暂停，营地与地下通道仍可撤离";
            case 2->"危险 · 追猎战可能遇到精英";
            case 1->"警戒 · 下一场普通战变为追猎战";
            default->"平静 · 威胁达到 20 后会出现追猎战";
        };
    }
    void extraFind(){
        if(r.kit.has(0)&&r.kit.random.nextInt(10)==0&&loot.size()<5)
            loot.add(RaidFind.treasure(r.kit.random.nextInt(3),r.map));
    }
    String title, info;
    RaidFight fight;
    private boolean hunted, fought, deleting, explained;
    final ArrayList<RaidItem> loot = new ArrayList<>();
    private final ArrayList<RaidItem> stock = new ArrayList<>();
    private int[] rewards = new int[0];
    int rewardCount(){return rewards.length;}
    int rewardCode(int index){return rewards[index];}
    private String[] containers;
    private long[] seeds;
    private int searched, altarCard, hunts;

    RaidRoute(Raid r) {
        this.r = r;
        Arrays.fill(path, -1);
        path[0] = 0;
        rooms[0] = new String[]{"入口"};
        for (int level = 1; level <= 15; level++) {
            rooms[level] = generate(level);
            connect(level);
        }
        // 偶遇旅人只替换支线上的重复补给点，保留每段首层的搜与打。
        for(int l:new int[]{2,7,12}){
            int last=rooms[l].length-1;
            if(last>=2&&"物资".equals(rooms[l][last]))rooms[l][last]="旅人";
        }
        r.kit.random.setSeed(Arrays.deepHashCode(rooms)^r.runId);
        onward();
    }

    private void descend(){
        deep=true;
        rooms[16]=new String[]{"旅人","物资"};
        rooms[17]=new String[]{"精英","战斗"};
        rooms[18]=new String[]{"物资","篝火"};
        rooms[19]=new String[]{"精英","祭坛"};
        rooms[20]=new String[]{"首领"};
        for(int i=16;i<=20;i++)connect(i);
        onward();
        r.note="已进入深渊。击败第 20 层首领才能撤离。";
    }

    // 每段首层固定给出搜、打两条路，第三层右侧有可选的上锁宝库。
    private String[] generate(int level) {
        if (level == 15) return new String[]{"首领"};
        if (level % 5 == 0) return new String[]{"营地"};
        if (level % 5 == 1) return new String[]{"战斗", "物资"};
        int zone = (level - 1) / 5;
        var row = new ArrayList<String>();
        if (level % 5 == 3) row.add("锁门");
        if (level % 5 == 4 || r.rng.nextInt(100) < 12 + zone * 17) row.add("精英");
        String[] pool = {"战斗","物资","篝火","商店","祭坛","传送阵","战斗","物资"};
        int width = Math.max(2 + r.rng.nextInt(3), row.size() + 1);
        while (row.size() < width) {
            String type = pool[r.rng.nextInt(pool.length)];
            if (!row.contains(type)) row.add(r.rng.nextInt(row.size() + 1), type);
        }
        if (row.remove("锁门")) row.add("锁门");
        return row.toArray(String[]::new);
    }

    // 从左到右按比例连接，邻线共享边界。锁门永远附加在常规路线之外。
    private void connect(int level) {
        int from = rooms[level - 1].length, to = rooms[level].length;
        edges[level] = new int[from];
        boolean afterLock = "锁门".equals(rooms[level - 1][from - 1]);
        boolean beforeLock = "锁门".equals(rooms[level][to - 1]);
        int lanes = afterLock ? from - 1 : from;
        int last = beforeLock ? to - 2 : to - 1;
        int shift = r.rng.nextInt(lanes);
        for (int i = 0; i < lanes; i++) {
            int left = (i * last + shift) / lanes;
            int right = ((i + 1) * last + shift) / lanes;
            for (int j = left; j <= right; j++) edges[level][i] |= 1 << j;
        }
        if (beforeLock) edges[level][lanes - 1] |= 1 << (to - 1);
        if (afterLock) edges[level][from - 1] = 1 << last;
    }

    boolean linked(int level, int from, int to) {
        return level > 0 && level <= lastFloor() && from >= 0 && from < edges[level].length
                && to >= 0 && to < rooms[level].length && (edges[level][from] & (1 << to)) != 0;
    }

    boolean visible(int level) { return level <= floor + 3 || level % 5 == 0; }

    String[] nodes(int level) {
        String[] labels = rooms[level].clone();
        for (int i = 0; i < labels.length; i++) {
            if ("战斗".equals(labels[i]) && (level > floor && threat >= 20 ||
                    level <= floor && path[level] == i && (hunts & (1 << level)) != 0)) labels[i] = "追猎";
        }
        return labels;
    }

    private RaidItem key() {
        for (RaidItem item : r.bag) if ("key".equals(item.kind)) return item;
        return null;
    }

    int guided() { return guided(floor + 1); }

    int guided(int level) {
        if (level <= floor || level > 13 || key() == null) return -1;
        int target = floor + 1;
        while (target <= 13 && target % 5 != 3) target++;
        if (level > target || target > 13) return -1;
        // 锁门和通向它的连线均在最右侧。偏离后只有连得上的路才会再次标记。
        int lane = path[floor], result = -1;
        for (int step = floor + 1; step <= target; step++) {
            lane = 31 - Integer.numberOfLeadingZeros(edges[step][lane]);
            if (step == level) result = lane;
        }
        return "锁门".equals(rooms[target][lane]) ? result : -1;
    }

    boolean choosing() { return "选路".equals(title); }
    boolean inventoryAllowed() { return fight == null && r.active; }
    void extract() { if (inventoryAllowed()&&(!deep||floor==20)) r.finish(true); }

    private void onward() {
        loot.clear();
        stock.clear();
        rewards = new int[0];
        containers = null;
        seeds = null;
        deleting = false;
        duel = false;
        title = "选路";
        info = "第 " + (floor + 1) + " 层 · " + (deep?"深渊":floor < 5 ? "外围" : floor < 10 ? "核心" : "禁区")
                + " · " + nextExit();
    }

    private String nextExit() {
        if(deep)return "击败 20 层首领可撤离";
        return floor < 5 ? "5 层免费撤离" : floor < 10 ? "10 层免费撤离" : "击败 15 层首领可撤离";
    }

    private void mapActions(ArrayList<RaidAction> out) {
        int level = floor + 1;
        String[] labels = nodes(level);
        int guide = guided();
        for (int i = 0; i < labels.length; i++) {
            if (!linked(level, path[floor], i)) continue;
            int lane = i;
            String type = labels[i];
            boolean locked = "锁门".equals(type) && key() == null;
            boolean divert = guide >= 0 && i != guide;
            String detail = switch (type) {
                case "战斗" -> "胜利得 150 金，临时牌三选一";
                case "追猎" -> threat>=80?"精英追猎者，额外生命和护盾":threat>=40?"可能遇到精英，必掉实体卡":"敌人额外 6 生命，消耗 20 威胁，必掉实体卡";
                case "物资" -> "书架藏有实体牌，前三次搜索免费";
                case "精英" -> "450 金和遗物，必掉实体卡或装备";
                case "首领" -> deep?"深渊化身，本职 S 级闪卡":Chapter.at(r.map + 1).nameOfBoss() + "，本职 A 或 S 实体牌";
                case "旅人" -> "交易或挑战寻宝人，或接受诅咒换未鉴定卡";
                case "锁门" -> locked ? "需要背包中的钥匙" : "消耗一把钥匙进入宝库";
                case "篝火" -> "恢复四分之一生命或强化一张牌";
                case "商店" -> "遗物、封印石和补给，400 金删牌";
                case "祭坛" -> "换一张牌，或献生命换取赐福";
                case "营地" -> "免费领取封印石，撤离或继续深入";
                default -> threat>=60?"传送阵封锁，仅可路过":"支付 600 金提前撤离";
            };
            if (divert) detail = "偏离钥匙路线 · " + detail;
            if (guide == i) detail = "钥匙路线 · " + detail;
            out.add(new RaidAction(GROUP, type, detail, locked ? null : () -> enter(lane, type), divert));
        }
    }

    private void enter(int lane, String type) {
        if ("锁门".equals(type) && !r.bag.remove(key())) return;
        if(!stepDanger())return;
        path[++floor] = lane;
        title = type;
        info = "";
        switch (type) {
            case "战斗", "追猎", "精英", "首领" -> startFight();
            case "旅人" -> info="寻宝人「暮鸦」守着一张封印牌。可绕行，也可争夺。";
            case "物资", "锁门" -> startSearch();
            case "商店" -> shop();
            case "篝火" -> info = "休息或强化一次，随后离开篝火";
            case "祭坛" -> {
                altarCard = skill(r.job, 2 + r.rng.nextInt(2), r.rng);
                info = "献上一张非实体牌换本职临时牌，或消耗 8 生命强化基础牌";
            }
            case "营地" -> {stoneTaken=false;info = "安全营地 · 继续后无法返回 · " + nextExit();}
            case "传送阵" -> info = (threat>=60?"威胁过高，传送阵封锁 · ":"可付费安全撤离 · ") + nextExit();
        }
    }

    private void startFight() {
        hunted = "追猎".equals(title);
        int foe = switch (title) {
            case "秘藏守卫" -> Chapter.at(r.map+1).boss;
            case "首领" -> Chapter.at(r.map + (deep?2:1)).boss;
            case "旅人" -> r.hp*2<r.maxHp?7:r.deck.size()>10?6:5;
            case "追猎" -> threat>=80?9:threat>=40&&r.kit.random.nextBoolean()?5+r.kit.random.nextInt(5):r.rng.nextInt(4);
            case "精英" -> 5 + (r.rng.nextInt(5) + r.map) % 5;
            default -> r.rng.nextInt(4);
        };
        fight = new RaidFight(r.job, r.hp, foe, floor, r.kit.combatDeck(r), r.rng.nextLong(),
                r.equipped("sword"), r.equipped("armor"), r.maxHp);
        r.kit.prepare(r,fight);
        fight.forgeDamage=r.forge("sword");
        fight.shield+=2*r.forge("armor");
        if(hidden){
            fight.enemyShield=8+4*r.map;
            fight.enemyHp=fight.enemyMax+=12;
        }
        if (hunted) {
            hunts |= 1 << floor;
            int more=threat>=80?18:6;
            if(threat>=80)fight.enemyShield+=10;
            if(r.kit.clock<0)threat-=20;
            fight.enemyMax+=more;
            fight.enemyHp+=more;
        }
        info = hidden?City.BOSS[r.map]:Duel.foeName(foe);
        if(deep){
            int extra=fight.enemyMax/4;
            fight.enemyMax+=extra;fight.enemyHp+=extra;
        }
    }

    private void combatActions(ArrayList<RaidAction> out) {
        for (int i = 0; i < fight.hand.size(); i++) {
            int slot = i;
            out.add(new RaidAction(GROUP, RaidCards.name(fight.hand.get(i)), fight.preview(i),
                    fight.playable(i) ? () -> combat(slot) : null));
        }
        out.add(new RaidAction(GROUP, "结束回合", fight.intent(), () -> combat(-1)));
    }

    // 训练场和远征共用出牌、敌方回合及致命伤结算。只有远征会转移物资。
    void resolveTurn(int slot) {
        if (slot < 0) fight.end();
        else fight.play(slot);
        r.hp = fight.hp;
        if(r.hp<=0&&r.kit.revive(r))fight.restoreAfterFall(r.hp,slot<0);
        if(r.hp>0&&fight.enemyHp<=0&&r.kit.has(1))r.hp=fight.hp=Math.min(r.maxHp,r.hp+5);
    }

    private void combat(int slot) {
        resolveTurn(slot);
        if(r.hp<=0){r.finish(false);return;}
        if(zone!=null){
            if(fight.enemyHp<=0||fight.escaped)zone.finishDuel(this);
            return;
        }
        if (fight.enemyHp > 0) return;
        boolean elite = Duel.isElite(fight.foe), boss = Duel.isBoss(fight.foe);
        fight = null;
        int gold = boss ? 900 : elite ? 450 : 150;
        int xp = hidden?40:boss ? 60 : elite ? 25 : 10;
        r.gold += gold;
        r.win(xp);
        if(hidden){
            hidden=false;hiddenWon=true;
            loot.add(new RaidItem(30+r.map,true));
        }else if (boss) {
            var prize=new RaidItem(skill(r.job, deep||r.rng.nextInt(4) == 0 ? 4 : 3, r.rng), true);
            if(deep){prize.foil=true;prize.value*=2;}
            loot.add(prize);
        }
        else {
            offer(elite);
            if(duel)loot.add(mystery());
            if (hunted || elite && r.rng.nextBoolean()) loot.add(card(r.rng, true));
            else if (elite) loot.add(equipment(r.rng));
            if(elite&&loot.size()<2)loot.add(RaidKit.roll(r.kit.random,floor/5));
            if(elite)r.kit.charges[3+r.kit.random.nextInt(4)]++;
        }
        fought = true;
        title = "战利品";
        info = "胜利 · +" + gold + " 金 · +" + xp + " 职业经验";
        explain();
    }

    private static int skill(int job, int grade, Random random) {
        if(grade==1){
            int slot=random.nextInt(6);
            return slot==4?26+job:slot==5?57+job:Forms.line(job,slot);
        }
        return Forms.line(job,random.nextInt(4))+grade-1;
    }

    private void offer(boolean elite) {
        int base = 2 + 8 * r.job;
        boolean support=!Forms.series(r.starter);
        int line=support?Forms.line(r.job,r.rng.nextInt(4)):r.starter;
        for (RaidItem item : r.deck) {
            int id = item.code % 100;
            if(Forms.series(id)&&RaidCards.job(id)==r.job)line=Forms.line(r.job,Forms.style(id));
        }
        rewards = new int[3];
        if(!fought&&!elite&&support){
            rewards[0]=r.starter>=57?Forms.line(r.job,2):base;
            rewards[1]=rewards[0]+4;
        } else {
            if (!fought && !elite) line = r.starter;
            // 同系列已有 B 牌时，第三层起优先补齐 A 牌，避免卡池扩充后难以成型。
            int branch=line;
            boolean advance=floor>=3&&r.deck.stream().anyMatch(i->i.code%100==branch+1)
                    &&r.deck.stream().noneMatch(i->i.code%100==branch+2);
            rewards[0] = line + (elite||advance ? 2 : 1);
            rewards[1] = elite && floor > 10 && r.rng.nextInt(5) == 0 ? line + 3
                    : different(r.job, 1);
        }
        int job = r.job;
        if (r.rng.nextBoolean()) {
            int first = 1 + r.rng.nextInt(2);
            for (int delta : new int[]{first, 3 - first}) {
                int other = (r.job + delta) % 3;
                if (r.canMix(2 + 8 * other)) { job = other; break; }
            }
        }
        rewards[2] = different(job, 2);
    }

    private int different(int job, int count) {
        int code;
        do {
            code = skill(job, 1 + r.rng.nextInt(2), r.rng);
        } while (code == rewards[0] || count > 1 && code == rewards[1]);
        return code;
    }

    private void explain() {
        if (!explained && loot.stream().anyMatch(RaidItem::card)) {
            info += " · 加入牌组可在战斗中使用，放入保险箱可防止阵亡丢失";
            explained = true;
        }
    }

    private void startSearch() {
        int n = 3 + r.rng.nextInt(4);
        searched = 0;
        containers = new String[n];
        seeds = new long[n];
        for (int i = 0; i < n; i++) {
            boolean rare = r.rng.nextInt(100) < 5 + floor * 2;
            containers[i] = i == 0 ? "书架" : i == 1 ? "药箱" : i == 2 ? "贵族柜"
                    : rare ? "保险箱" : r.rng.nextBoolean() ? "书架" : "贵族柜";
            seeds[i] = r.rng.nextLong();
        }
        info = "前三次搜索免费，之后每次 +5 威胁，强开另加 15";
    }

    String containerName(int i){return containers[i];}
    int searchCost(int i){
        int extra=freeSearches()==0&&!bonusSearch()?5:0;
        return extra+("保险箱".equals(containers[i])?15:0);
    }
    private void searchActions(ArrayList<RaidAction> out) {
        for (int i = 0; i < containers.length; i++) {
            int index = i;
            String name = containers[i];
            boolean done = (searched & (1 << i)) != 0;
            int danger = searchCost(i);
            String type = switch (name) {
                case "书架" -> "偏向实体牌";
                case "药箱" -> "药品和卷轴";
                case "贵族柜" -> "偏向珍宝";
                default -> "强开 · 稀有卡或珍宝";
            };
            String cost = danger == 0 ? "免费" : "+" + danger + " 威胁";
            out.add(new RaidAction(GROUP, (i + 1) + " · " + name, done ? "已搜" : type + " · " + cost,
                    done ? null : () -> search(index, danger)));
        }
        out.add(new RaidAction(GROUP, "离开房间", "未搜索的容器将无法再打开", this::onward));
    }

    private void search(int index, int danger) {
        if(freeSearches()==0&&bonusSearch())bonusUsed=true;
        container=containers[index];
        searched |= 1 << index;
        if(!stepDanger())return;
        raise(danger);
        Random random = new Random(seeds[index]);
        boolean rich = deep || "锁门".equals(title);
        int roll = random.nextInt(100);
        RaidItem item = switch (containers[index]) {
            case "书架" -> roll < 78 ? card(random, rich) : seal(random);
            case "贵族柜" -> roll < 70 ? treasure(random, rich) : roll < 85 ? keyItem() : equipment(random);
            case "药箱" -> roll < 60 ? potion() : roll < 80 ? seal(random) : scroll();
            default -> roll < 60 ? card(random, true) : treasure(random, true);
        };
        loot.add(item);
        int count=switch(container){
            case "保险箱"->4;
            case "贵族柜"->2+random.nextInt(2);
            case "药箱"->2;
            default->1;
        };
        while(loot.size()<count){
            int chance=random.nextInt(100);
            if(container.equals("药箱"))loot.add(chance<75?potion():scroll());
            else if(chance<15)loot.add(keyItem());
            else if(chance<28)loot.add(card(random,rich));
            else loot.add(treasure(random,rich));
        }
        if(container.equals("保险箱"))loot.set(loot.size()-1,RaidKit.roll(r.kit.random,Math.min(3,floor/5+1)));
        if(container.equals("贵族柜")&&r.kit.random.nextInt(4)==0)loot.add(RaidKit.roll(r.kit.random,floor/5));
        if(container.equals("书架")){
            r.note=r.kit.bookshelf()+"，按 P 查看";
        }
        extraFind();
        info = container+" · 搜查完成";
        explain();
    }

    private RaidItem card(Random random, boolean rare) {
        int roll = random.nextInt(100);
        int grade = roll < (rare ? 2 : 0) + floor / 4 ? 4 : roll < (rare ? 20 : 2) + floor ? 3
                : rare || roll < 32 + 2 * floor ? 2 : 1;
        int job = random.nextBoolean() ? r.job : random.nextInt(3);
        return new RaidItem(skill(job, grade, random), true);
    }

    private RaidItem treasure(Random random, boolean rare) {
        int rank = rare ? 2 : 0;
        while (rank < 6 && random.nextInt(100) < 35 + 2 * floor) rank++;
        return RaidFind.treasure(rank,random.nextBoolean()?r.map:random.nextInt(3));
    }

    private RaidItem equipment(Random random) {
        return switch (random.nextInt(4)) {
            case 0 -> new RaidItem("sword", "余烬短剑", "首击伤害 +2", 2, 350);
            case 1 -> new RaidItem("armor", "守夜甲", "开战获得 4 盾", 2, 300);
            case 2 -> new RaidItem("charm", "火种坠饰", "篝火额外回复 5 生命", 2, 200);
            default -> {
                int size = new int[]{12,16,20,25,30}[random.nextInt(Math.min(5,3 + (floor - 1) / 5))];
                RaidItem pack = new RaidItem("pack", size + " 格行囊", "装备后替换背包容量", 2, size * 20);
                pack.code = size;
                yield pack;
            }
        };
    }

    private RaidItem seal(Random random) {
        int grade = 1 + random.nextInt(Math.min(4, 2 + (floor - 1) / 5));
        RaidItem seal = new RaidItem("seal", "DCBAS".charAt(grade) + " 级封印卷轴",
                "将同级或更低的临时牌转成实体", 1, new int[]{0,100,300,900,3000}[grade]);
        seal.code = grade;
        return seal;
    }

    private RaidItem keyItem() { return new RaidItem("key", "宝库钥匙", "可打开一处锁门", 1, 200); }
    private RaidItem potion() { return new RaidItem("potion", "秘药", "恢复 15 生命", 1, 150); }
    private RaidItem scroll() { return new RaidItem("exit", "撤离卷轴", "战斗外立即撤离", 1, 400); }

    private void shop() {
        stock.add(potion());
        stock.add(equipment(r.rng));
        stock.add(seal(r.rng));
        stock.add(scroll());
        stock.add(RaidKit.stone());
        stock.add(RaidKit.roll(r.kit.random,floor/5));
        stock.add(card(r.rng, false));
        info = "遗物购买后立即生效，其余物品放入背包，每件限购一次";
    }

    private void shopActions(ArrayList<RaidAction> out) {
        if (deleting) {
            r.deleteActions(out, () -> {
                r.gold -= 400;
                deleting = false;
                info = "删牌成功 · 已支付 400 金";
            });
            out.add(new RaidAction(GROUP, "返回商店", "取消删牌", () -> deleting = false));
            return;
        }
        for (RaidItem item : stock) {
            int price=(item.relic()?350:item.value)*(r.city.has(4,r.map)?194:200)/100;
            if(item.relic()){
                String reason=r.kit.error(item);
                out.add(new RaidAction(GROUP,"激活 "+item.name+" · "+price+" 金",
                    (r.gold<price?"金币不足 · ":reason!=null?reason+" · ":"")+item.effect(),
                    reason!=null||r.gold<price?null:()->{
                        if(stock.remove(item)){r.gold-=price;r.kit.equip(r,item);}
                    },true));
                continue;
            }
            String error = r.gold < price ? "金币不足" : !RaidGrid.fits(r.bag,r.bagSize,item) ? "背包空间不足" : "";
            out.add(new RaidAction(GROUP, item.label() + " · " + price, error.isEmpty() ? item.info() : error + " · " + item.effect(),
                    error.isEmpty() ? () -> {
                        stock.remove(item);
                        r.gold -= price;
                        r.bag.add(item);
                        info = "已购买 " + item.label() + " · 已支付 " + price + " 金";
                    } : null));
        }
        boolean canDelete = r.gold >= 400 && r.deck.stream().filter(i -> !i.physical).count() > 5;
        out.add(new RaidAction(GROUP, "删牌 · 400", "仅限初始或临时牌，至少留五张", canDelete ? () -> deleting = true : null));
        out.add(new RaidAction(GROUP, "离开商店", nextExit(), this::onward));
    }

    private void altarActions(ArrayList<RaidAction> out) {
        var basics = r.deck.stream().filter(i -> i.code % 100 <= 1 && Raid.upgradable(i.code)).toList();
        out.add(new RaidAction(GROUP, "火焰赐福", "消耗 8 生命，所有打击和防御强化一级，最高 +3",
                r.hp <= 8 || basics.isEmpty() ? null : () -> {
                    r.hp -= 8;
                    basics.forEach(RaidItem::upgrade);
                    onward();
                }, true));
        out.add(new RaidAction(GROUP, "离开祭坛", nextExit(), this::onward));
        for (RaidItem old : r.deck) {
            if (old.physical || old.code % 100 == altarCard) continue;
            out.add(new RaidAction(GROUP, old.name + " → " + RaidCards.name(altarCard),
                    "换为临时牌 · " + RaidCards.desc(altarCard), () -> {
                        r.deck.set(r.deck.indexOf(old), new RaidItem(altarCard, false));
                        onward();
                    }, true));
        }
    }

    private void restActions(ArrayList<RaidAction> out) {
        int heal = (r.maxHp + 3) / 4 + (r.equipped("charm")?5+2*r.forge("charm"):0)+(r.city.has(1,r.map)?2:0);
        out.add(new RaidAction(GROUP, "休息", "回复 " + heal + " 生命并离开", r.hp < r.maxHp ? () -> {
            r.hp = Math.min(r.maxHp, r.hp + heal);
            onward();
        } : null));
        out.add(new RaidAction(GROUP, "离开篝火", nextExit(), this::onward));
        r.upgradeActions(out, this::onward);
    }

    private void exitActions(ArrayList<RaidAction> out, int price) {
        long cards = java.util.stream.Stream.of(r.deck,r.bag,r.safe).flatMap(ArrayList::stream)
                .filter(i -> i.physical && i.card()).count();
        String value = "实体牌 " + cards + " 张 · 总值 " + (r.risk() + r.protectedValue()) + " · 已保护 " + r.protectedValue();
        if (!loot.isEmpty()) value = "放弃未拿奖励 · " + value;
        if(price>0&&threat>=60)out.add(new RaidAction(GROUP,"传送阵已封锁",warning(),null));
        else out.add(new RaidAction(GROUP, price == 0 ? "安全撤离" : "撤离 · 600 金",
                r.gold < price ? "金币不足 · " + value : value, r.gold < price ? null : () -> {
                    r.gold -= price;
                    extract();
                }, !loot.isEmpty()));
        if (floor < 15) out.add(new RaidAction(GROUP, "继续深入", "无法返回 · " + nextExit(), this::onward, price == 0));
    }

    private void camp(ArrayList<RaidAction> out){
        exitActions(out,0);
        if(floor==5&&!echoUsed&&r.city.has(6,r.map)){
            String[] scenes={"王座下的密室","霜镜后的温泉","神殿里的星火"};
            String[] gifts={"拾得 250 金","恢复 15 生命","获得 100 金，恢复 8 生命"};
            out.add(new RaidAction(GROUP,"回响 · "+scenes[r.map],gifts[r.map]+"，每局一次",()->{
                if(echoUsed)return;
                echoUsed=true;
                r.gold+=new int[]{250,0,100}[r.map];
                r.hp=Math.min(r.maxHp,r.hp+new int[]{0,15,8}[r.map]);
                info=scenes[r.map]+" · "+gifts[r.map];
            }));
        }
        if(floor==10&&!hiddenWon&&r.city.complete(r.map)){
            out.add(new RaidAction(GROUP,"挑战 "+City.BOSS[r.map],
                "隐藏首领，有额外生命和护盾。阵亡会损失物资，胜利可拾取实体牌「"+RaidCards.name(30+r.map)+"」并返回营地。",
                ()->{hidden=true;title="秘藏守卫";startFight();},true));
        }
        if(!stoneTaken){
            out.add(new RaidAction(GROUP,"拾取封印石","每处营地一次，放入背包后按 K 封印紫色及以上遗物",
                !RaidGrid.fits(r.bag,r.bagSize,RaidKit.stone())?null:()->{r.bag.add(RaidKit.stone());stoneTaken=true;}));
        }
    }

    private void rewardActions(ArrayList<RaidAction> out) {
        if(floor==10&&hiddenWon){
            r.takeActions(out,loot);
            out.add(new RaidAction(GROUP,"返回营地","未拾取的专属牌将丢失",()->{
                loot.clear();title="营地";info="守卫已败，可安全撤离或继续深入";
            },!loot.isEmpty()));
            return;
        }
        for (int code : rewards) {
            String label = "DCBAS".charAt(RaidCards.grade(code)) + " " + RaidCards.name(code);
            String detail = "临时 · " + Raid.JOBS[RaidCards.job(code)] + " " + RaidCards.cost(code) + "费 · " + RaidCards.desc(code);
            if (!r.canEquip(code)) detail = "请先移出实体牌 · " + detail;
            out.add(new RaidAction(GROUP, label, detail, r.canEquip(code) ? () -> {
                r.deck.add(new RaidItem(code, false));
                rewards = new int[0];
                if (loot.isEmpty()) onward();
            } : null));
        }
        r.takeActions(out, loot);
        if (floor == 15 || floor==20) {
            exitActions(out, 0);
            if(floor==15)out.add(new RaidAction(GROUP,"进入深渊","未拾取奖励将丢失。第 16～20 层禁用卷轴，首领掉落 S 级闪卡。",this::descend,true));
        }
        else out.add(new RaidAction(GROUP, "继续前进", "放弃剩余奖励", this::onward, !loot.isEmpty()));
    }

    private RaidItem mystery(){
        RaidItem item=new RaidItem("mystery","未鉴定封印牌","B 至 S 级，在背包或主城鉴定",1,1200);
        int roll=r.rng.nextInt(100);
        item.code=skill(r.rng.nextInt(3),roll<8?4:roll<40?3:2,r.rng);
        item.foil=r.rng.nextInt(10)==0;
        return item;
    }
    private void offerMystery(){
        title="战利品";info="请取走封印牌，可在背包中鉴定";
        loot.add(mystery());
    }
    private void traveler(ArrayList<RaidAction> out){
        out.add(new RaidAction(GROUP,"挑战暮鸦","对方会根据你的血量和牌组选择迎战方式。胜利额外获得封印牌。",
            ()->{duel=true;startFight();}));
        out.add(new RaidAction(GROUP,"接受契约","获得一张封印牌，牌组加入无法打出的「厄运」。可在商店删去。",
            r.deck.size()>=20?null:()->{r.deck.add(new RaidItem(29,false));offerMystery();},true));
        out.add(new RaidAction(GROUP,"购买封印牌","支付 1200 金，免除诅咒。",
            r.gold<1200?null:()->{r.gold-=1200;offerMystery();},true));
        out.add(new RaidAction(GROUP,"绕行","放弃这次交易，继续爬塔",this::onward));
    }

    void searchChoices(ArrayList<RaidAction> out,int index){
        if(!searching()||loot.isEmpty())return;
        r.takeOne(out,loot,loot.get(index));
        out.add(new RaidAction(GROUP,"放弃拾取","放弃剩余 "+loot.size()+" 件物品，返回房间。",loot::clear,true));
    }
    void actions(ArrayList<RaidAction> out) {
        if (!r.active) return;
        if (fight != null) combatActions(out);
        else if(zone!=null){
            if(loot.isEmpty())zone.actions(this,out);else searchChoices(out,0);
        }
        else switch (title) {
            case "选路" -> mapActions(out);
            case "旅人" -> traveler(out);
            case "物资", "锁门" -> {
                if (!loot.isEmpty()) {
                    searchChoices(out,0);
                } else searchActions(out);
            }
            case "战利品" -> rewardActions(out);
            case "篝火" -> restActions(out);
            case "商店" -> shopActions(out);
            case "祭坛" -> altarActions(out);
            case "营地" -> camp(out);
            case "传送阵" -> exitActions(out, 600);
            default -> throw new IllegalStateException(title);
        }
    }
}
