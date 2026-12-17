package com.it.zuiwen.db;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.LongSupplier;

final class JdbcSaves implements SaveStore {
    private final boolean sqlite;
    interface Open {Connection connect() throws SQLException;}
    private final long id;
    private final Open open;
    private final LongSupplier current;

    JdbcSaves(long id,Open open,LongSupplier current,boolean sqlite){
        this.id=id;this.open=open;this.current=current;this.sqlite=sqlite;
    }
    private Connection connection() throws SQLException {
        if(current.getAsLong()!=id)throw new SQLException("session","28000");
        return open.connect();
    }
    // 整个仓库和当前一局共用一个版本。单句条件更新同时提交转移的两端。
    @Override public RaidEntry readRaid()throws SQLException{
        try(var c=connection();var ddl=c.createStatement()){
            String key=sqlite?"INTEGER":"BIGINT UNSIGNED";
            ddl.executeUpdate("CREATE TABLE IF NOT EXISTS ember_raid (account_id "+key+" PRIMARY KEY,"
                    +"revision BIGINT NOT NULL,payload "+(sqlite?"BLOB":"LONGBLOB")+" NOT NULL,"
                    +"FOREIGN KEY(account_id) REFERENCES ember_accounts(id) ON DELETE CASCADE)");
            try(var p=c.prepareStatement("SELECT r.revision,r.payload FROM ember_accounts a LEFT JOIN "
                    +"ember_raid r ON a.id=r.account_id WHERE a.id=? AND a.enabled=1")){
                p.setLong(1,id);
                try(var rs=p.executeQuery()){
                    if(!rs.next())throw new SQLException("disabled","28000");
                    long v=rs.getLong(1);
                    return rs.wasNull()?null:new RaidEntry(v,rs.getBytes(2));
                }
            }
        }
    }
    @Override public void writeRaid(long expected,byte[] payload)throws SQLException{
        try(var c=connection()){writeRaid(c,expected,payload);}
    }
    private void writeRaid(Connection c,long expected,byte[] payload)throws SQLException{
        String sql=expected==0?"INSERT INTO ember_raid(payload,account_id,revision) "
                +"SELECT ?,id,1 FROM ember_accounts WHERE id=? AND enabled=1"
                :"UPDATE ember_raid SET payload=?,revision=revision+1 WHERE account_id=? AND revision=? "
                +"AND EXISTS(SELECT 1 FROM ember_accounts a WHERE a.id=ember_raid.account_id AND a.enabled=1)";
        try(var p=c.prepareStatement(sql)){
            p.setBytes(1,payload);p.setLong(2,id);
            if(expected!=0)p.setLong(3,expected);
            if(p.executeUpdate()!=1)throw new SQLException("stale","40001");
        }catch(SQLException e){
            if(e.getErrorCode()==1062||sqlite&&e.getErrorCode()==19)throw new SQLException("stale","40001",e);
            throw e;
        }
    }
    public Map<Slot,Entry> read() throws SQLException {
        String sql="SELECT s.slot,s.revision,s.updated_at,s.payload FROM ember_accounts a "
                +"LEFT JOIN ember_saves s ON s.account_id=a.id WHERE a.id=? AND a.enabled=1";
        var saves=new EnumMap<Slot,Entry>(Slot.class);
        try(var c=connection();var p=c.prepareStatement(sql)){
            p.setLong(1,id);
            try(var r=p.executeQuery()){
                if(!r.next())throw new SQLException("disabled","28000");
                do{
                    int slot=r.getInt(1);
                    if(!r.wasNull() && slot>=0 && slot<Slot.values().length)
                        saves.put(Slot.values()[slot],new Entry(r.getLong(2),time(r,3),r.getBytes(4)));
                }while(r.next());
            }
        }
        return saves;
    }
    static LocalDateTime time(ResultSet r,int i)throws SQLException{
        return LocalDateTime.parse(r.getString(i).replace(' ','T'));
    }
    // 条件更新防止第二个客户端无提示覆盖新进度，首存由联合主键保证唯一。
    public void write(Slot slot,long expected,Data data) throws SQLException {
        commit(slot,expected,data,List.of(),Map.of());
    }
    @FunctionalInterface private interface Operation<T> { T run(Connection c)throws SQLException; }
    private <T> T transaction(Operation<T> operation)throws SQLException{
        try(var c=connection()){
            c.setAutoCommit(false);
            try{
                T result=operation.run(c);
                c.commit();
                return result;
            }catch(SQLException|RuntimeException e){
                try{c.rollback();}catch(SQLException rollback){e.addSuppressed(rollback);}
                throw e;
            }
        }
    }
    @Override public List<Career.Badge> commit(Slot slot,long expected,Data data,List<Career.Progress> progress,Map<String,Integer> entries)throws SQLException{
        return transaction(c->{
            var added=new JdbcCareer(c,id,sqlite).record(progress,entries);
            writeSlot(c,slot,expected,data);
            return added;
        });
    }
    // 两个窗口同时出发时，在同一事务中检查另一模式的版本并提交本局。
    private void checkOther(Connection c,boolean raid,long expected)throws SQLException{
        if(!sqlite)try(var lock=c.prepareStatement("SELECT id FROM ember_accounts WHERE id=? AND enabled=1 FOR UPDATE")){
            lock.setLong(1,id);
            try(var rs=lock.executeQuery()){if(!rs.next())throw new SQLException("disabled","28000");}
        }
        String sql=raid?"SELECT revision FROM ember_raid WHERE account_id=?":
                "SELECT revision FROM ember_saves WHERE account_id=? AND slot=?";
        try(var q=c.prepareStatement(sql)){
            q.setLong(1,id);
            if(!raid)q.setInt(2,Slot.AUTO.ordinal());
            try(var rs=q.executeQuery()){
                if((rs.next()?rs.getLong(1):0)!=expected)throw new SQLException("stale","40001");
            }
        }
    }
    @Override public void depart(long expected,byte[] payload,long autoRevision)throws SQLException{
        transaction(c->{checkOther(c,false,autoRevision);writeRaid(c,expected,payload);return null;});
    }
    @Override public List<Career.Badge> commitAuto(long expected,Data data,List<Career.Progress> progress,
                                                  Map<String,Integer> entries,long raidRevision)throws SQLException{
        return transaction(c->{
            checkOther(c,true,raidRevision);
            var added=new JdbcCareer(c,id,sqlite).record(progress,entries);
            writeSlot(c,Slot.AUTO,expected,data);
            return added;
        });
    }
    @Override public void importRuns(List<Career.Progress> progress,Map<String,Integer> entries)throws SQLException{
        transaction(c->new JdbcCareer(c,id,sqlite).record(progress,entries));
    }
    @Override public Career.Catalog catalog()throws SQLException{
        return transaction(c->new JdbcCareer(c,id,sqlite).catalog());
    }
    @Override public Career.Page career(int boardPage,int historyPage)throws SQLException{
        return transaction(c->new JdbcCareer(c,id,sqlite).read(boardPage,historyPage));
    }
    private void writeSlot(Connection c,Slot slot,long expected,Data data)throws SQLException{
        String sql=expected==0
            ?"INSERT INTO ember_saves(job,chapter,floor_no,wins,payload,slot,account_id,revision) "
                +"SELECT ?,?,?,?,?,?,id,1 FROM ember_accounts WHERE id=? AND enabled=1"
            :"UPDATE ember_saves SET job=?,chapter=?,floor_no=?,wins=?,payload=?,revision=revision+1 "
                +(sqlite?",updated_at=strftime('%Y-%m-%d %H:%M:%f','now','localtime') ":"")
                +"WHERE slot=? AND account_id=? AND revision=? "
                +"AND EXISTS(SELECT 1 FROM ember_accounts a WHERE a.id=ember_saves.account_id AND a.enabled=1)";
        try(var p=c.prepareStatement(sql)){
            p.setString(1,data.job());p.setInt(2,data.chapter());p.setInt(3,data.floor());
            p.setInt(4,data.wins());p.setBytes(5,data.payload());p.setInt(6,slot.ordinal());p.setLong(7,id);
            if(expected!=0)p.setLong(8,expected);
            if(p.executeUpdate()!=1)throw new SQLException("stale","40001");
        }catch(SQLException e){
            if(e.getErrorCode()==1062||sqlite&&e.getErrorCode()==19)throw new SQLException("stale","40001",e);
            throw e;
        }
    }
}
