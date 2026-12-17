package com.it.zuiwen.db;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.List;

/** 已登录账号自己的两个档位。写入时必须带上上次读取的版本号。 */
public interface SaveStore {
    enum Slot { AUTO, MANUAL }
    record Data(String job,int chapter,int floor,int wins,byte[] payload) {}
    record Entry(long revision,LocalDateTime updated,byte[] payload) {}
    record RaidEntry(long revision,byte[] payload) {}
    default RaidEntry readRaid()throws SQLException{throw new SQLException("当前账号不支持远征");}
    default void writeRaid(long expected,byte[] payload)throws SQLException{throw new SQLException("当前账号不支持远征");}
    Map<Slot,Entry> read() throws SQLException;
    void write(Slot slot,long expected,Data data) throws SQLException;
    default List<Career.Badge> commit(Slot slot,long expected,Data data,List<Career.Progress> progress,Map<String,Integer> entries)throws SQLException{
        write(slot,expected,data);
        return List.of();
    }
    default void importRuns(List<Career.Progress> progress,Map<String,Integer> entries)throws SQLException{}
    default Career.Catalog catalog()throws SQLException{throw new SQLException("缺少典藏服务");}
    default Career.Page career(int boardPage,int historyPage)throws SQLException{
        throw new SQLException("缺少战绩服务");
    }
}
