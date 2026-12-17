package com.it.zuiwen.ui;

import java.io.*;
import java.util.List;

public class RaidFightTest {
    static RaidFight setup(int job, int foe, int... cards) {
        return new RaidFight(job, new int[]{100,85,80}[job], foe, 1, cards, 128L, false, false);
    }

    static void use(RaidFight f, int... cards) {
        for (int c : cards) {
            int i = f.hand.indexOf(c);
            assert f.playable(i) : c + " in " + f.hand;
            f.play(i);
        }
    }

    static RaidFight combo(int job, int... cards) {
        RaidFight f = setup(job, 5, cards);
        use(f, cards);
        assert f.energy == 0;
        return f;
    }

    static void nineCombos() {
        var f = combo(0, 2,3,0);
        assert f.enemyMax - f.enemyHp == 21 && f.hand.size() == 1;
        f = combo(0, 6,1,7);
        assert f.enemyMax - f.enemyHp == 19 && f.shield == 15;
        f = combo(1, 10,11,12);
        assert f.enemyMax - f.enemyHp == 20 && f.poison == 0 && f.hand.size() == 1;
        f = combo(1, 14,15,16);
        assert f.enemyMax - f.enemyHp == 33;
        f = combo(2, 18,19,1);
        assert f.shield == 5 && f.burn == 2;
        f.end();
        assert f.enemyMax - f.enemyHp == 18 && f.burn == 1;
        f = combo(2, 22,23,1);
        assert f.shield == 10 && f.frozen && f.enemyMax - f.enemyHp == 5;
        f.end();
        assert f.hp == 80;
        f = combo(0, 22,23,7);
        assert f.shield == 7 && f.enemyMax - f.enemyHp == 16;
        f = combo(1, 2,14,15,3);
        assert f.enemyMax - f.enemyHp == 38 && f.hand.size() == 2;
        f = setup(2, 0, 10,11,1,22,23);
        use(f, 10,11,1);
        f.end();
        assert f.poison == 3;
        f.hand.add(0);
        use(f, 22,23,0);
        int hp = f.hp;
        f.end();
        assert f.hp == hp && f.enemyMax - f.enemyHp == 22 && f.poison == 2;
    }

    static void powersAndUpgrades() {
        var f = setup(0, 4, 5,2,4,0);
        use(f, 5,2);
        f.end();
        use(f, 4,0);
        assert f.energy == 1 && f.enemyMax - f.enemyHp == 5+27+6;
        f = setup(0, 4, 9,6,8,1);
        use(f, 9,6);
        f.end();
        assert f.shield == 5;
        use(f, 8,6,1);
        f.end();
        assert f.enemyMax - f.enemyHp == 18 && f.hp == 96;
        f = setup(1, 4, 13,10,11,11);
        use(f, 13,10);
        f.end();
        use(f, 11);
        assert !f.playable(f.hand.indexOf(11));
        f.play(f.hand.indexOf(11));
        assert f.poison == 4 && f.energy == 2;
        f.end();
        assert f.poison == 4;
        f = setup(1, 4, 17,14,15);
        use(f, 17,14);
        f.end();
        use(f, 15);
        assert f.mark > 0 && f.energy == 3;
        f = setup(2, 4, 21,18,20,0,1);
        use(f, 21,18);
        assert f.hand.size() == 3 && f.enemyMax - f.enemyHp == 8;
        f.end();
        use(f, 18,20);
        assert f.burn == 0 && f.enemyMax - f.enemyHp == 42;
        f = setup(2, 4, 25,22,23,24);
        use(f, 25,22);
        f.end();
        int full = f.incoming();
        use(f, 23,24);
        assert f.enemyMax - f.enemyHp == 27 && f.frozen;
        // 先前的寒冷仍生效，以无寒冷的首领为基准核对减伤。
        var baseline = setup(2, 4, 1);
        baseline.end();
        assert full == baseline.incoming()*7/10;
        assert f.incoming() == Math.max(0, baseline.incoming()*4/10-5);
        int loss = f.incoming();
        f.end();
        assert f.hp == 80-loss && f.shield == 8;
        use(f, 22,23);
        assert !f.frozen && f.cold == 2 && f.shield == 13;
        assert RaidCards.upgradable(200) && !RaidCards.upgradable(300);
        assert !RaidCards.upgradable(12) && !RaidCards.upgradable(26);
        f = new RaidFight(0, 90, 0, 1, new int[]{100,201,300}, 77, true, true);
        use(f, 100,201,300);
        assert f.shield == 13 && f.enemyMax - f.enemyHp == 18;
        for (int i=0; i<29; i++) {
            assert !RaidCards.name(i).isEmpty() && !RaidCards.desc(i).isEmpty();
            assert RaidCards.cost(i) == 1 || RaidCards.cost(i) == 2;
            assert RaidCards.job(i) == (i<2 ? -1 : i>=26 ? i-26 : (i-2)/8);
            assert RaidCards.grade(i) == (i<2 ? 0 : i>=26 ? 1 : (i-2)%4+1);
        }
    }

    static void deathAndDraw() {
        var f = setup(1, 0, 10,18);
        use(f, 10,18);
        f.enemyHp = 2;
        assert f.incoming() == 0;
        f.end();
        assert f.enemyHp == 0 && f.hp == 85;
        f = setup(1, 9, 10,14,18);
        use(f, 10,14);
        f.enemyHp = 4;
        use(f, 18);
        assert f.enemyHp == f.enemyMax/3 && f.poison == 0 && f.burn == 0 && f.mark == 0;
        f.enemyHp = 1;
        f.end();
        use(f, 10);
        assert f.enemyHp == 0;
        f = setup(2, 0, 28);
        use(f, 28);
        assert f.hand.isEmpty() && f.discard.size() == 1;
        f.end();
        assert f.hand.equals(List.of(28));
        f = setup(2, 4, 26,27,28);
        f.hp = 70;
        use(f, 26,27,28);
        assert f.hp == 79 && f.hand.isEmpty() && f.exhaust.size() == 2;
        f.end();
        assert f.hand.equals(List.of(28));
        f = setup(2, 0, 28,28,28,28,28,28,28,28,28,28,28,28);
        f.hand.addAll(f.draw.subList(0,5));
        f.draw.subList(0,5).clear();
        use(f, 28);
        assert f.hand.size() == 10 && f.draw.size() == 1;
    }

    static void bossRules() {
        var f = setup(2, 10, 18,0,0,0,0);
        use(f, 18);
        f.end();
        use(f, 0);
        assert f.enemyMax - f.enemyHp == 11;
        f.end();
        assert f.hand.size() == 4 && f.enemyMax - f.enemyHp == 15;
        var dragon = setup(1, 11, 14,0);
        use(dragon, 14,0);
        dragon.end();
        var normal = setup(1, 11, 14,0);
        use(normal, 14);
        normal.end();
        assert normal.incoming() > dragon.incoming();
    }

    static void orderAndImmunity() {
        var f = setup(0, 4, 8,6);
        f.end();
        f.enemyHp = 1;
        f.hp = 1;
        use(f, 8,6);
        f.end();
        assert f.hp == 0 && f.enemyHp == 1;
        f = setup(0, 7, 8,22,23);
        use(f, 8,22,23);
        f.end();
        assert f.hp == 100 && f.enemyMax - f.enemyHp == 5;
        f = setup(1, 9, 10,18,14);
        use(f, 10,18,14);
        f.enemyHp = 1;
        assert f.incoming() == 0;
        f.end();
        assert f.hp == 85 && f.enemyHp == 18 && f.mark == 0 && f.burn == 0 && f.poison == 0;
        f = setup(2, 10, 2,14,0,1,1);
        use(f, 2,14);
        f.end();
        use(f, 0);
        // 两次命中先分别破甲增伤，再分别经过女皇的霜镜。
        assert f.enemyMax - f.enemyHp == 5 + 5 + 3 + 5;
        f = setup(2, 10, 1,1,1,1,1);
        f.end();
        use(f, 1,1,1);
        f.end();
        assert f.hand.size() == 5 && f.hp == 80;
        f = setup(1, 2, 0,10);
        f.end();
        use(f, 10);
        f.end();
        assert f.enemyShield == 5;
        use(f, 0);
        assert f.enemyShield == 0 && f.enemyMax - f.enemyHp == 7;
    }

    static void previewMatchesPlay() {
        for (int foe=0; foe<12; foe++) {
            var f = setup(1, foe, 1,18,10,22,1);
            for (int turn=0; turn<8 && f.hp>0 && f.enemyHp>0; turn++) {
                int hp = f.hp;
                int attack = turn%2 == 0 ? 18 : 22;
                use(f, f.hand.contains(attack) ? attack : 10);
                if (f.enemyHp == 0) break;
                int i = f.hand.indexOf(1);
                String forecast = f.preview(i);
                f.play(i);
                int loss = f.incoming();
                assert forecast.endsWith("预计受到" + loss + "点伤害") : forecast;
                f.end();
                assert f.hp == Math.max(0,hp-loss) : foe;
            }
        }
        var f = setup(0, 4, 9,9,1);
        int i = f.hand.indexOf(9);
        f.preview(i);
        assert f.playable(i);
        use(f, 9);
        f.end();
        assert !f.playable(f.hand.indexOf(9)) && f.exhaust.size() == 1;
        f = new RaidFight(2, 83, 0, 1, new int[]{26}, 0, false, false, 88);
        use(f, 26);
        assert f.hp == 88;
    }

    static void resumeAndPreview() throws Exception {
        var f = setup(1, 4, 10,11,14,15,0);
        use(f, 10,11);
        var bytes = new ByteArrayOutputStream();
        try (var out = new ObjectOutputStream(bytes)) { out.writeObject(f); }
        RaidFight g;
        try (var in = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
            g = (RaidFight)in.readObject();
        }
        for (int i=0; i<10; i++) assert !f.preview(f.hand.indexOf(14)).isBlank();
        use(f, 14);
        use(g, 14);
        assert g.hand.equals(f.hand) && g.enemyHp == f.enemyHp;
        for (int i=0; i<4; i++) {
            f.end();
            g.end();
            assert g.hand.equals(f.hand) && g.hp == f.hp && g.enemyHp == f.enemyHp;
        }
    }

    public static void main(String[] args) throws Exception {
        nineCombos();
        powersAndUpgrades();
        deathAndDraw();
        bossRules();
        orderAndImmunity();
        previewMatchesPlay();
        resumeAndPreview();
        System.out.println("RaidFightTest passed");
    }
}
