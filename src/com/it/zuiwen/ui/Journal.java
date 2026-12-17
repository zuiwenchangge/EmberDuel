package com.it.zuiwen.ui;

import com.it.zuiwen.db.SaveStore;
import com.it.zuiwen.db.Career;
import java.util.List;
import java.util.ArrayList;
import com.it.zuiwen.db.SaveStore.*;
import java.io.IOException;
import java.nio.file.Path;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

/** 读档预览与当前局分离，读档前绝不修改当前角色。界面串行提交读写。 */
public final class Journal {
    private final SaveStore store;
    private final String player;
    private final EnumMap<Slot,Entry> entries=new EnumMap<>(Slot.class);
    private final EnumMap<Slot,Tower> previews=new EnumMap<>(Slot.class);
    private long autoRevision;
    private final List<Career.Progress> pending=new ArrayList<>();
    private List<Career.Badge> unlocked=List.of();
    public List<Career.Badge> unlocked(){return unlocked;}
    public Career.Page career(int board,int history)throws SQLException{return store.career(board,history);}
    public Career.Catalog catalog()throws SQLException{return store.catalog();}
    // 仅缓存本次登录已成功提交的发现。回退或切换存档不会抹去更高的强化记录。
    private final Map<String,Integer> recorded=new HashMap<>();
    private static void discoveries(Tower t,Map<String,Integer> found){
        var d=t.duel;
        for(var item:Loadout.Item.values()){
            if(d.kit.owns(item))found.merge(item.name(),d.kit.level(item),Math::max);
        }
        if(d.seal)found.put("SEAL",0);
        // 旧档中只导入已走过的路，不能把地图预告或尚未结束的奇遇当成遭遇。
        int visited=t.floor()-1+(t.phase()==Tower.Phase.BATTLE?1:0);
        for(int i=0;i<visited;i++)found.put("FOE_"+t.node(i,t.visited(i)).foe(),0);
    }
    private static Career.Progress progress(Tower t){
        var d=t.duel;
        Career.Battle result=null;
        if(t.phase()==Tower.Phase.BATTLE&&(!d.enemy.isAlive()||!d.hero.isAlive())){
            int number=(t.chapter()-1)*Tower.FLOORS+t.floor();
            result=new Career.Battle(number,d.hero.isAlive(),d.enemy.name,d.round,d.hero.HP,d.hero.maxHP);
        }
        return new Career.Progress(d.runSeed,d.kit.job.name(),d.wins,result);
    }
    public Journal(SaveStore store,String player){
        this.store=store;this.player=player;
    }
    public void refresh(boolean login)throws SQLException{
        var rows=store.read();
        entries.clear();entries.putAll(rows);previews.clear();
        for(var e:entries.entrySet()){
            try {previews.put(e.getKey(),SaveGame.restore(player,e.getValue().payload()));}
            catch(IOException ignored){ /* 保留损坏档位，另一个档位仍可用。 */ }
        }
        if(login){
            acceptAuto();
            // 旧档只补录可证实的进度，不推测缺失的逐场记录。
            var old=previews.values().stream().map(Journal::progress)
                    .filter(p->p.wins()>0||p.battle()!=null).toList();
            var found=new HashMap<String,Integer>();
            for(var t:previews.values())discoveries(t,found);
            if(!old.isEmpty()||!found.isEmpty())store.importRuns(old,found);
            recorded.putAll(found);
        }
    }
    private long revision(Slot slot){return exists(slot)?entries.get(slot).revision():0;}
    public void acceptAuto(){autoRevision=revision(Slot.AUTO);}
    public boolean exists(Slot slot){return entries.containsKey(slot);}
    public Tower preview(Slot slot){return previews.get(slot);}
    public String time(Slot slot){
        return entries.get(slot).updated().format(DateTimeFormatter.ofPattern("yyyy-MM-dd  HH:mm:ss"));
    }
    public Tower load(Slot slot)throws IOException{
        if(!exists(slot))throw new IOException("空档位");
        Tower t=SaveGame.restore(player,entries.get(slot).payload());
        acceptAuto();
        return t;
    }
    void exportSlot(Slot slot,Path file)throws IOException{
        TravelFile.exportTo(previews.get(slot),file);
    }
    /** 确认时写入已预览的同一份快照，不再读取可能已被换掉的外部文件。 */
    final class Incoming {
        private final long expected=revision(Slot.MANUAL);
        private final Data checked;
        final Tower preview;
        private Incoming(Tower t){preview=t;checked=SaveGame.capture(t);}
        void confirm()throws SQLException,IOException{
            if(revision(Slot.MANUAL)!=expected)throw new SQLException("stale","40001");
            var current=SaveGame.restore(player,checked.payload());
            // 与当前对局的待重试结算分离。沿用原始种子，重复导入不会再次累加战绩。
            var found=new HashMap<String,Integer>();
            discoveries(current,found);
            var run=progress(current);
            var runs=run.wins()>0||run.battle()!=null?List.of(run):List.<Career.Progress>of();
            unlocked=store.commit(Slot.MANUAL,expected,checked,runs,found);
            found.forEach((k,v)->recorded.merge(k,v,Math::max));
            entries.put(Slot.MANUAL,new Entry(expected+1,LocalDateTime.now(),checked.payload()));
            previews.put(Slot.MANUAL,current);
        }
    }
    Incoming prepareImport(Path file)throws IOException{
        return new Incoming(TravelFile.read(file,player));
    }
    public void write(Slot slot,Data data)throws SQLException{
        long rev=slot==Slot.AUTO?autoRevision:revision(slot);
        Tower check;
        try {check=SaveGame.restore(player,data.payload());}
        catch(IOException e){throw new SQLException("存档校验失败","22000",e);}
        var now=progress(check);
        if(now.battle()!=null&&!pending.contains(now))pending.add(now);
        var found=new HashMap<String,Integer>();
        discoveries(check,found);
        found.entrySet().removeIf(e->recorded.getOrDefault(e.getKey(),-1)>=e.getValue());
        try{
            unlocked=store.commit(slot,rev,data,List.copyOf(pending),found);
            recorded.putAll(found);
        }
        catch(SQLException e){
            if("40001".equals(e.getSQLState()))pending.clear();
            throw e;
        }
        pending.clear();
        entries.put(slot,new Entry(rev+1,LocalDateTime.now(),data.payload()));
        previews.put(slot,check);
        if(slot==Slot.AUTO)autoRevision=rev+1;
    }
}
