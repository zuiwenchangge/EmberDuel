package com.it.zuiwen.ui;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import static com.it.zuiwen.ui.Preview.check;

/** 遍历每张章图的所有分支，检查最少选择数、精英绕行与旧存档换章。 */
public class AtlasTest {
    static int paths(Tower t){
        check(t.count(0)==3);
        int[] choices={1,1,1},paths={1,1,1};
        boolean triple=false;
        for(int row=1;row<Tower.FLOORS;row++){
            int width=t.count(row);
            check(row==9?width==1:width>=3&&width<=5);
            var events=EnumSet.noneOf(Tower.Event.class);
            if(row<9)for(int b=0;b<width;b++)check(events.add(t.node(row,b).event()));
            int[] next=new int[width],min=new int[width];
            Arrays.fill(min,Integer.MAX_VALUE);
            int last=0;
            for(int a=0;a<paths.length;a++){
                int count=0,elite=0;
                for(int b=0;b<width;b++)if(t.linked(row,a,b)){
                    check(b>=last);last=b;
                    if(Duel.isElite(t.node(row,b).foe()))elite++;
                    count++;
                }
                check(count>=1&&count<=3);
                if(row%3==1)check(elite>0&&elite<count);
                if(count==3)triple=true;
                for(int b=0;b<width;b++)if(t.linked(row,a,b)){
                    next[b]+=paths[a];
                    min[b]=Math.min(min[b],choices[a]+(count>1?1:0));
                }
            }
            for(int n:next)check(n>0);
            choices=min;paths=next;
        }
        check(triple&&choices[0]>=5&&t.node(9,0).foe()==t.region().boss);
        return paths[0];
    }

    static void migrate(Path fixture,int wins)throws Exception{
        var t=SaveGame.restore("OldRun",Files.readAllBytes(fixture));
        check(t.originalMap&&t.duel.wins==wins&&t.floor()==wins%10+1);
        t=SaveTest.copy(t);
        int chapter=t.chapter();
        while(t.chapter()==chapter){
            check(t.originalMap);
            t.enter(t.lane(0));
            if(t.phase()==Tower.Phase.EVENT){t.decide(0);t.fight();}
            var d=t.duel;
            while(d.enemy.isAlive()){d.enemy.HP=1;d.play(0);}
            d.advance();
            if(d.rewardPending())d.choose(Duel.Reward.STRENGTH);
            t.proceed();t=SaveTest.copy(t);
        }
        check(!t.originalMap&&t.routeCount()==3);
        paths(t);
    }

    public static void main(String[] args)throws Exception{
        var stats=new IntSummaryStatistics();
        for(int seed=0;seed<1000;seed++){
            var tower=new Tower(SaveTest.PLAYER,new int[]{6,10,4},new Random(seed));
            stats.accept(paths(tower));
            if(seed%10==0)SaveTest.copy(tower);
        }
        System.out.println("PASS 1000 maps, complete paths per map "+stats);
        if(args.length>0){
            for(int wins:new int[]{2,13,22})migrate(Path.of(args[0],"map-"+wins+".sav"),wins);
            System.out.println("PASS original maps, round trips and transition to new chapters");
        }
    }
}
