package com.it.zuiwen.ui;

import java.util.ArrayList;
import java.util.Arrays;

/** 每个节点都能无钥匙继续，固定层只能进入营地或首领。 */
public class RaidRouteTest {
    public static void main(String[] args) throws Exception {
        for (int map = 0; map < 3; map++) {
            for (int seed = 0; seed < 256; seed++) checkMap(start(map, seed));
            expedition(map, 5);
            expedition(map, 15);
            expedition(map, 20);
        }
        keepsake();
        stranger();
        defeat();
        searchAndThreat();
        keyPath();
        roomCosts();
        firstRewards();
        System.out.println("RaidRouteTest OK");
    }

    private static Raid start(int map, int seed) {
        Raid r = new Raid();
        r.map = map;
        r.rng.setSeed(seed);
        r.depart();
        assert r.active;
        return r;
    }

    private static void checkMap(Raid r) {
        RaidRoute route = r.route;
        assert route.floor == 0 && route.choosing();
        assert Arrays.equals(route.nodes(1), new String[]{"战斗", "物资"});
        for (int level = 1; level <= 15; level++) {
            String[] nodes = route.nodes(level);
            if (level % 5 == 0) {
                assert Arrays.equals(nodes, new String[]{level == 15 ? "首领" : "营地"});
            } else {
                assert nodes.length >= 2 && nodes.length <= 4;
            }
            String[] previous = route.nodes(level - 1);
            boolean[] accessible = new boolean[nodes.length];
            for (int from = 0; from < previous.length; from++) {
                boolean bypass = false;
                for (int to = 0; to < nodes.length; to++) {
                    if (!route.linked(level, from, to)) continue;
                    if (!previous[from].equals("锁门")) accessible[to] = true;
                    if (!nodes[to].equals("锁门")) bypass = true;
                }
                assert bypass;
            }
            for (boolean reachable : accessible) assert reachable;
        }
    }

    private static ArrayList<RaidAction> actions(Raid r) {
        var out = new ArrayList<RaidAction>();
        r.route.actions(out);
        return out;
    }

    private static void choose(Raid r, String... labels) {
        var options = actions(r);
        for (String label : labels) {
            for (RaidAction a : options) {
                if (a.run() != null && a.label().startsWith(label)) {
                    a.run().run();
                    return;
                }
            }
        }
        throw new AssertionError(r.route.title + " " + options);
    }

    private static RaidItem bring(Raid r, int id, String slot) {
        RaidItem card = new RaidItem(id, true);
        card.slot = slot;
        r.vault.add(card);
        return card;
    }

    private static void defeat() {
        var r = new Raid();
        var lost = bring(r, 2, "牌组");
        var safe = bring(r, 3, "保险箱");
        r.depart();
        choose(r, "战斗");
        for (int i = 0; i < 60 && r.active; i++) choose(r, "结束回合");
        assert !r.active && r.escapes == 0;
        assert r.vault.contains(safe) && !r.vault.contains(lost);
    }

    private static void searchAndThreat() throws Exception {
        for (int seed = 0; seed < 500; seed++) {
            Raid r = start(0, seed);
            choose(r, "物资");
            var options = actions(r);
            if (options.stream().noneMatch(a -> a.label().contains("保险箱"))) continue;
            Raid saved = RaidCodec.decode(RaidCodec.encode(r));
            for (int i = 0; i < options.size()-1; i++) {
                actions(r).get(i).run().run();
                actions(saved).get(i).run().run();
                assert r.route.info.equals(saved.route.info);
                assert r.route.threat == saved.route.threat;
                if (i < 3) assert r.route.threat == 0;
                choose(r, "放弃拾取");
                choose(saved, "放弃拾取");
                assert actions(r).get(i).run() == null;
            }
            int danger = r.route.threat;
            assert danger >= 20;
            choose(r, "离开房间");
            if (actions(r).stream().noneMatch(a -> a.label().equals("追猎"))) continue;
            choose(r, "追猎");
            assert r.route.threat == danger - 20 && !r.route.inventoryAllowed();
            fight(r);
            assert r.gold == 150 && r.xp[0] == 10;
            assert actions(r).get(0).label().equals("B 追击");
            choose(r, "入箱 ");
            choose(r, "B 追击");
            assert r.safe.size() == 1 && r.deck.size() == 8 && r.route.choosing();
            return;
        }
        throw new AssertionError("没有找到追猎路线");
    }

    private static void keyPath() {
        var r = new Raid();
        RaidItem key = new RaidItem("key","钥匙","",1,100);
        key.slot = "背包";
        r.vault.add(key);
        r.rng.setSeed(37);
        r.depart();
        for (int level = 1; level <= 3; level++) {
            int guided = r.route.guided();
            assert r.bag.contains(key) && guided >= 0;
            for (var action : actions(r)) {
                if (!action.label().equals(r.route.nodes(level)[guided])) assert action.confirm();
            }
            choose(r, r.route.nodes(level)[guided]);
            assert r.route.path[level] == guided;
            if (level == 3) break;
            fight(r);
            choose(r, "离开", "继续");
        }
        assert !r.bag.contains(key) && r.route.title.equals("锁门");
    }

    private static Raid secondFloor(String wanted) {
        for (int seed = 0; seed < 300; seed++) {
            var r = new Raid();
            r.rng.setSeed(seed);
            r.bank = r.carry = 1000;
            r.depart();
            choose(r, "物资");
            choose(r, "离开房间");
            if (actions(r).stream().anyMatch(a -> a.label().equals(wanted))) {
                choose(r, wanted);
                return r;
            }
        }
        throw new AssertionError(wanted);
    }

    private static void roomCosts() {
        Raid r = secondFloor("商店");
        choose(r, "秘药");
        assert r.gold == 700 && r.bag.get(0).kind.equals("potion");
        choose(r, "删牌");
        choose(r, "返回商店");
        assert r.gold == 700;
        choose(r, "删牌");
        choose(r, "删除");
        assert r.gold == 300 && r.deck.size() == 6;
        r = secondFloor("传送阵");
        choose(r, "撤离");
        assert !r.active && r.bank == 400;
        r = secondFloor("祭坛");
        choose(r, "火焰赐福");
        assert r.hp == 92 && r.codes()[0] == 100 && r.codes()[5] == 101;
        r = secondFloor("篝火");
        choose(r, "强化");
        assert r.codes()[0] == 100 && r.route.choosing();
        r = secondFloor("精英");
        fight(r);
        assert r.gold == 1450 && r.xp[0] == 25;
        assert actions(r).get(0).label().startsWith("A ");
        choose(r, "装包 ");
        assert r.bag.get(0).physical;
    }

    private static void firstRewards() throws Exception {
        for (int job = 0; job < 3; job++) {
            for (int starter : new int[]{2+job*8, 6+job*8, 26+job}) {
                var r = new Raid();
                r.rng.setSeed(37);
                r.job = job;
                r.starter = starter;
                r.depart();
                choose(r, "战斗");
                fight(r);
                var choices = actions(r).stream().map(RaidAction::label).toList();
                assert choices.size() == 4 && choices.stream().distinct().count() == 4;
                if (starter < 26) assert choices.contains("B "+RaidCards.name(starter+1));
                else {
                    assert choices.contains("C "+RaidCards.name(2+job*8));
                    assert choices.contains("C "+RaidCards.name(6+job*8));
                }
                var copy = RaidCodec.decode(RaidCodec.encode(r));
                assert actions(copy).stream().map(RaidAction::label).toList().equals(choices);
            }
        }
    }

    // 使用真实出牌操作，预测能击杀时先击杀，否则按敌方意图防御。
    private static void fight(Raid r) {
        while (r.active && r.route.fight != null) {
            var f = r.route.fight;
            assert f.round < 60;
            var all = actions(r);
            int best = f.hand.size(), score = 0;
            for (int i = 0; i < f.hand.size(); i++) {
                if (all.get(i).run() == null) continue;
                int priority = switch (f.hand.get(i) % 100) {
                    case 1, 6 -> f.incoming() > 2 ? 55 : 1;
                    case 7 -> f.shield > 0 ? 48 : 5;
                    case 2, 22 -> 60;
                    case 3, 14 -> 40;
                    default -> 20;
                };
                if (all.get(i).detail().contains("击败对手")) priority = 100;
                if (priority > score) {
                    best = i;
                    score = priority;
                }
            }
            all.get(best).run().run();
        }
        assert r.active;
    }

    private static void keepsake() throws Exception {
        for(int seed=0;seed<100;seed++){
            Raid r=start(0,seed);
            choose(r,"物资"); choose(r,"1 · 书架");
            if(actions(r).stream().noneMatch(a->a.label().startsWith("入组 ")))continue;
            choose(r,"入箱 ");long id=r.safe.get(0).id;
            choose(r,"离开房间");
            if(actions(r).stream().noneMatch(a->a.label().equals("战斗")))continue;
            choose(r,"战斗");
            while(r.active)choose(r,"结束回合");
            r=RaidCodec.decode(RaidCodec.encode(r));
            assert r.vault.size()==1&&r.vault.get(0).id==id;
            r.job=RaidCards.job(r.vault.get(0).code);r.starter=2+r.job*8;
            var opts=new ArrayList<RaidAction>();r.actions(opts);
            opts.stream().filter(a->a.label().startsWith("入组 ")).findFirst().orElseThrow().run().run();
            r.depart();assert r.deck.get(7).id==id&&r.vault.isEmpty();
            return;
        }
        throw new AssertionError("实体牌未能带回");
    }
    private static void stranger()throws Exception{
        var r=secondFloor("旅人");
        choose(r,"接受契约");
        assert r.deck.get(7).code==29;
        choose(r,"装包 ");
        assert r.bag.get(0).kind.equals("mystery");
        long id=r.bag.get(0).id;
        r=RaidCodec.decode(RaidCodec.encode(r));
        var opts=new ArrayList<RaidAction>();r.actions(opts);
        opts.stream().filter(a->a.label().startsWith("鉴定")).findFirst().orElseThrow().run().run();
        assert r.bag.get(0).card()&&r.bag.get(0).id==id;
        assert RaidCards.grade(r.bag.get(0).code)>=2;
        var f=new RaidFight(0,100,1,2,new int[]{29,0},42,false,false);
        assert !f.playable(f.hand.indexOf(29));
        r=secondFloor("旅人");choose(r,"挑战");fight(r);choose(r,"装包 ");
        assert !r.bag.isEmpty();
    }
    private static void expedition(int map, int target) {
        expedition(map,target,r->{});
    }

    static void expedition(int map,int target,java.util.function.Consumer<Raid> onMap) {
        var r = new Raid();
        r.map = map;
        r.rng.setSeed(37);
        r.wanderer=target==5;
        if (target >= 15) {
            bring(r, 7, "牌组");
            bring(r, 14, "牌组");
            bring(r, 3, "牌组");
        }
        r.depart();
        while (r.route.floor < target) {
            assert r.route.choosing();
            onMap.accept(r);
            choose(r, "营地","首领","物资","篝火","祭坛","商店","传送阵","战斗","精英","旅人");
            fight(r);
            switch (r.route.title) {
                case "物资" -> {
                    choose(r, "1 · 书架");
                    choose(r, "装包 ", "放弃拾取");
                    choose(r, "离开房间");
                }
                case "篝火" -> choose(r, "休息", "强化 ");
                case "祭坛" -> choose(r, "火焰赐福", "离开祭坛");
                case "商店" -> choose(r, "离开商店");
                case "旅人" -> choose(r,"绕行");
                case "传送阵", "营地" -> {
                    if (r.route.floor < target) choose(r, "继续深入");
                }
                case "战利品" -> {
                    if (r.route.floor == 15) {
                        choose(r, "入箱 ");
                        if(target==20)choose(r,"进入深渊");
                    }else if(r.route.floor==20)choose(r,"入组 ","装包 ");
                    else choose(r, "继续前进");
                }
                default -> throw new AssertionError(r.route.title);
            }
        }
        int hp = r.hp;
        choose(r, "安全撤离");
        assert !r.active && !r.vault.isEmpty() && r.escapes == 1;
        if (target == 20)assert r.vault.stream().anyMatch(i->i.label().contains("闪"));
        if (target >= 15) {
            assert r.bossMask == 1 << map && r.safeSize == 4;
            assert r.vault.stream().anyMatch(i -> i.card() && RaidCards.job(i.code) == 0 && RaidCards.grade(i.code) >= 3);
        }
        System.out.println(Raid.MAPS[map]+" " + target + "层撤离 HP=" + hp + " 金=" + r.bank + " 物资=" + r.vault.size());
    }
}
