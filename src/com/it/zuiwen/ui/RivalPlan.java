package com.it.zuiwen.ui;

import java.util.*;

/** 只枚举对手当前手牌的合法顺序，不查看玩家手牌或下一张抽牌。 */
final class RivalPlan {
    private int best=Integer.MIN_VALUE;
    private int[] order={};
    private final RaidFight start;

    private RivalPlan(RaidFight f){start=f;}
    static int[] choose(RaidFight f){
        var p=new RivalPlan(f);
        p.search(f,new int[5],0,f.hand.size());
        // -1 表示无牌可出。空数组专用于提前一回合发出撤离信号。
        return p.order.length==0?new int[]{-1}:p.order;
    }
    private void search(RaidFight f,int[] path,int depth,int held){
        if(depth>0){
            int score=10*(start.enemyHp-f.enemyHp)+5*(start.enemyShield-f.enemyShield)
                + (f.shield-start.shield)*(start.hp*2<start.maxHp?9:5)
                + (f.hp-start.hp)*9+12*f.poison+16*f.burn+8*f.cold
                + (f.frozen?85:0)+9*f.mark+6*f.sunder+4*(f.hand.size()+depth)
                +(f.enemyHp==0?10000:0)-(f.hp==0?15000:0);
            for(int i=0;i<depth;i++)if(RaidCards.grade(path[i])==4)score+=50;
            if(score>best){best=score;order=Arrays.copyOf(path,depth);}
        }
        if(depth==path.length||f.enemyHp==0||f.hp==0)return;
        var seen=new HashSet<Integer>();
        for(int i=0;i<held;i++){
            int code=f.hand.get(i);
            if(!seen.add(code)||!f.playable(i))continue;
            path[depth]=code;
            var next=f.simulation();next.play(i);
            search(next,path,depth+1,held-1);
        }
    }
    static int pressure(int[] plan){
        int n=0;
        for(int c:plan)if(c>=0)n+=switch(c%100){
            case 1,5,6,8,9,11,13,17,21,23,25,26,28->0;
            case 12->12;
            default->RaidCards.base(c);
        };
        return n;
    }
    static String intent(int[] plan,int hits){
        if(plan.length==0)return "准备撤离";
        boolean guard=false,poison=false,heal=false;
        for(int c:plan){
            if(c<0)return "休整";
            switch(c%100){
                case 10,11,12,31 -> poison=true;
                case 26,27 -> heal=true;
                case 1,6,8,9,23 -> guard=true;
            }
        }
        String action=poison?"施加剧毒":heal?"恢复生命":hits>=2?"发动连击":
                guard?"准备防御":hits==1?"准备进攻":"积蓄力量";
        return hits>=2?action+" ×"+hits:action;
    }
}
