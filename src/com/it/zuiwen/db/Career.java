package com.it.zuiwen.db;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/** 账号战绩只描述已经发生的结果，不回写角色数值。 */
public final class Career {
    private Career(){}
    public static final int PAGE=6;
    public record Battle(int number,boolean won,String foe,int rounds,int hp,int maxHP){}
    public record Progress(long seed,String job,int wins,Battle battle){}
    public record Stats(int best,long total,long bosses,int jobs){}
    public record Rank(long position,String name,int best,long total,long bosses,boolean self){}
    public record History(LocalDateTime time,String job,Battle battle){}
    public record Page(Stats stats,long rank,long players,List<Rank> board,
                       Map<Badge,LocalDateTime> earned,long battles,List<History> history){}
    /** 只对有逐场结算的对局计算胜率，避免从旧存档推断回合数。 */
    public record Results(long fights,long wins,long rounds,int fastest) {
        public static final Results NONE=new Results(0,0,0,0);
        public Results plus(Results b){
            int quick=fastest==0||b.fastest==0?Math.max(fastest,b.fastest):Math.min(fastest,b.fastest);
            return new Results(fights+b.fights,wins+b.wins,rounds+b.rounds,quick);
        }
    }
    public record Catalog(Map<String,Integer> entries,Map<String,Results> foes,
                          Map<String,Results> jobs,Results total,Stats career) {}
    public enum Badge {
        FIRST("初燃","赢得首场战斗",1,0),
        THREE("三战三捷","单局达到 3 胜",3,2),
        SKILLS("融会贯通","单局 5 胜，解锁全部技能",5,4),
        SUMMIT("暮钟破晓","首次击败章节首领",1,7),
        RELICS("遗物收藏家","单局集齐 6 件遗物",6,8),
        TWICE("再攀高峰","单局达到 20 胜",20,10),
        ALL_JOBS("三途旅者","三个职业各胜一场",3,6),
        VETERAN("久经沙场","累计取得 30 胜",30,1),
        KINGS("钟声止息","累计击败 3 次章节首领",3,11);
        public final String title,hint;
        public final int goal,art;
        Badge(String title,String hint,int goal,int art){
            this.title=title;this.hint=hint;this.goal=goal;this.art=art;
        }
        public long value(Stats stats){
            return switch(this){
                case SUMMIT,KINGS -> stats.bosses();
                case VETERAN -> stats.total();
                case ALL_JOBS -> stats.jobs();
                case RELICS -> {
                    int n=0;
                    for(int win:new int[]{2,5,8,10,12,15})if(stats.best()>=win)n++;
                    yield n;
                }
                default -> stats.best();
            };
        }
    }
}
