package com.it.zuiwen.db;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;
import static com.it.zuiwen.db.Career.*;

/** 与存档共享连接和事务。单局最高进度只会增加，回退存档不会重复累计胜场。 */
final class JdbcCareer {
    private final Connection db;
    private final long owner;
    private final boolean sqlite;
    JdbcCareer(Connection db,long owner,boolean sqlite){this.db=db;this.owner=owner;this.sqlite=sqlite;}

    private void requireAccount(boolean lock)throws SQLException{
        String sql="SELECT id FROM ember_accounts WHERE id=? AND enabled=1"+(lock&&!sqlite?" FOR UPDATE":"");
        try(var p=db.prepareStatement(sql)){
            p.setLong(1,owner);
            try(var r=p.executeQuery()){
                if(!r.next())throw new SQLException("disabled","28000");
            }
        }
    }
    private Stats stats()throws SQLException{
        String sql="SELECT COALESCE(MAX(best_wins),0),COALESCE(SUM(best_wins),0),"
                +"COALESCE(SUM(FLOOR(best_wins / 10)),0),COUNT(DISTINCT job) "
                +"FROM ember_runs WHERE account_id=? AND best_wins>0";
        try(var p=db.prepareStatement(sql)){
            p.setLong(1,owner);
            try(var r=p.executeQuery()){
                r.next();return new Stats(r.getInt(1),r.getLong(2),r.getLong(3),r.getInt(4));
            }
        }
    }
    private Map<Badge,LocalDateTime> badges()throws SQLException{
        var earned=new EnumMap<Badge,LocalDateTime>(Badge.class);
        try(var p=db.prepareStatement("SELECT badge,unlocked_at FROM ember_achievements WHERE account_id=?")){
            p.setLong(1,owner);
            try(var r=p.executeQuery()){
                while(r.next()){
                    try{earned.put(Badge.valueOf(r.getString(1)),JdbcSaves.time(r,2));}
                    catch(IllegalArgumentException ignored){ /* 兼容其他版本添加的成就。 */ }
                }
            }
        }
        return earned;
    }
    Catalog catalog()throws SQLException{
        requireAccount(false);
        var entries=new HashMap<String,Integer>();
        try(var p=db.prepareStatement("SELECT entry_key,best_level FROM ember_collection WHERE account_id=?")){
            p.setLong(1,owner);
            try(var r=p.executeQuery()){
                while(r.next())entries.put(r.getString(1),r.getInt(2));
            }
        }
        var foes=new HashMap<String,Results>();
        var jobs=new HashMap<String,Results>();
        Results total=Results.NONE;
        String query="""
            SELECT b.foe,r.job,COUNT(*),SUM(b.won),SUM(b.rounds),MIN(CASE WHEN b.won=1 THEN b.rounds END)
            FROM ember_battles b JOIN ember_runs r USING(account_id,run_seed)
            WHERE b.account_id=? GROUP BY b.foe,r.job
            """;
        try(var p=db.prepareStatement(query)){
            p.setLong(1,owner);
            try(var r=p.executeQuery()){
                while(r.next()){
                    var part=new Results(r.getLong(3),r.getLong(4),r.getLong(5),r.getInt(6));
                    foes.merge(r.getString(1),part,Results::plus);
                    jobs.merge(r.getString(2),part,Results::plus);
                    total=total.plus(part);
                }
            }
        }
        return new Catalog(Map.copyOf(entries),Map.copyOf(foes),Map.copyOf(jobs),total,stats());
    }
    private void collect(Map<String,Integer> entries)throws SQLException{
        if(entries.isEmpty())return;
        String sql="INSERT INTO ember_collection(account_id,entry_key,best_level) VALUES(?,?,?) "
            +(sqlite?"ON CONFLICT(account_id,entry_key) DO UPDATE SET best_level=MAX(best_level,?)"
                    :"ON DUPLICATE KEY UPDATE best_level=GREATEST(best_level,?)");
        try(var p=db.prepareStatement(sql)){
            for(var e:entries.entrySet()){
                p.setLong(1,owner);p.setString(2,e.getKey());p.setInt(3,e.getValue());p.setInt(4,e.getValue());
                p.addBatch();
            }
            p.executeBatch();
        }
    }
    List<Badge> record(List<Progress> progress,Map<String,Integer> entries)throws SQLException{
        if(progress.isEmpty()&&entries.isEmpty())return List.of();
        requireAccount(true);
        collect(entries);
        if(progress.isEmpty())return List.of();
        String run="INSERT INTO ember_runs(account_id,run_seed,job,best_wins) VALUES(?,?,?,?) "
                +(sqlite?"ON CONFLICT(account_id,run_seed) DO UPDATE SET best_wins=MAX(best_wins,?)"
                        :"ON DUPLICATE KEY UPDATE best_wins=GREATEST(best_wins,?)");
        String fight="INSERT INTO ember_battles(account_id,run_seed,battle_no,won,foe,rounds,hp,max_hp) "
                +"VALUES(?,?,?,?,?,?,?,?) "+(sqlite?"ON CONFLICT(account_id,run_seed,battle_no,won) DO NOTHING"
                        :"ON DUPLICATE KEY UPDATE id=id");
        try(var p=db.prepareStatement(run);var q=db.prepareStatement(fight)){
            for(var value:progress){
                p.setLong(1,owner);p.setLong(2,value.seed());p.setString(3,value.job());
                p.setInt(4,value.wins());p.setInt(5,value.wins());p.executeUpdate();
                Battle b=value.battle();
                if(b==null)continue;
                q.setLong(1,owner);q.setLong(2,value.seed());q.setInt(3,b.number());q.setBoolean(4,b.won());
                q.setString(5,b.foe());q.setInt(6,b.rounds());q.setInt(7,b.hp());q.setInt(8,b.maxHP());q.executeUpdate();
            }
        }
        Stats current=stats();
        var earned=badges();
        var added=new ArrayList<Badge>();
        try(var p=db.prepareStatement("INSERT INTO ember_achievements(account_id,badge) VALUES(?,?)")){
            for(Badge badge:Badge.values()){
                if(earned.containsKey(badge)||badge.value(current)<badge.goal)continue;
                p.setLong(1,owner);p.setString(2,badge.name());p.executeUpdate();added.add(badge);
            }
        }
        return List.copyOf(added);
    }

    Page read(int boardPage,int historyPage)throws SQLException{
        if(boardPage<0||historyPage<0)throw new IllegalArgumentException();
        requireAccount(false);
        var board=new ArrayList<Rank>();
        var history=new ArrayList<History>();
        long self=0,players=0,battles;
        // RANK 只按单局最好成绩排名。同分者按账号 ID 固定显示顺序。
        String sql="""
            WITH scores AS (
                SELECT r.account_id, a.username, MAX(r.best_wins) AS best, SUM(r.best_wins) AS total,
                       SUM(FLOOR(r.best_wins / 10)) AS bosses
                FROM ember_runs r JOIN ember_accounts a ON a.id=r.account_id
                WHERE a.enabled=1 AND r.best_wins>0 GROUP BY r.account_id,a.username
            ), ranked AS (
                SELECT scores.*, RANK() OVER (ORDER BY best DESC) AS place,
                       ROW_NUMBER() OVER (ORDER BY best DESC,account_id) AS pos, COUNT(*) OVER () AS players
                FROM scores
            )
            SELECT * FROM ranked WHERE account_id=? OR pos BETWEEN ? AND ? OR pos=1 ORDER BY pos
            """;
        long start=(long)boardPage*PAGE;
        try(var p=db.prepareStatement(sql)){
            p.setLong(1,owner);p.setLong(2,start+1);p.setLong(3,start+PAGE);
            try(var r=p.executeQuery()){
                while(r.next()){
                    players=r.getLong("players");
                    long place=r.getLong("place"),pos=r.getLong("pos");
                    boolean mine=r.getLong("account_id")==owner;
                    if(mine)self=place;
                    if(pos>start&&pos<=start+PAGE)
                        board.add(new Rank(place,r.getString("username"),r.getInt("best"),r.getLong("total"),r.getLong("bosses"),mine));
                }
            }
        }
        try(var p=db.prepareStatement("SELECT COUNT(*) FROM ember_battles WHERE account_id=?")){
            p.setLong(1,owner);
            try(var r=p.executeQuery()){r.next();battles=r.getLong(1);}
        }
        String log="SELECT b.finished_at,r.job,b.battle_no,b.won,b.foe,b.rounds,b.hp,b.max_hp "
                +"FROM ember_battles b JOIN ember_runs r USING(account_id,run_seed) "
                +"WHERE b.account_id=? ORDER BY b.id DESC LIMIT ? OFFSET ?";
        try(var p=db.prepareStatement(log)){
            p.setLong(1,owner);p.setInt(2,PAGE);p.setLong(3,(long)historyPage*PAGE);
            try(var r=p.executeQuery()){
                while(r.next()){
                    var b=new Battle(r.getInt(3),r.getBoolean(4),r.getString(5),r.getInt(6),r.getInt(7),r.getInt(8));
                    history.add(new History(JdbcSaves.time(r,1),r.getString(2),b));
                }
            }
        }
        return new Page(stats(),self,players,List.copyOf(board),Map.copyOf(badges()),battles,List.copyOf(history));
    }
}
