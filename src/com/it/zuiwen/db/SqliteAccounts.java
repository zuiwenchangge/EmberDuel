package com.it.zuiwen.db;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.sql.*;

/** SQLite 驱动自带 Windows 原生库，游戏无须连接外部服务。 */
public final class SqliteAccounts extends JdbcAccounts {
    private final String url;

    public SqliteAccounts(Path file)throws IOException,SQLException{
        file=file.toAbsolutePath().normalize();
        Files.createDirectories(file.getParent());
        url="jdbc:sqlite:"+file.toUri().toASCIIString()+"?foreign_keys=on&busy_timeout=5000&transaction_mode=IMMEDIATE";
        try(var schema=SqliteAccounts.class.getResourceAsStream("/db/sqlite.sql")){
            if(schema==null)throw new IOException("缺少 SQLite 建表文件");
            String ddl=new String(schema.readAllBytes(),StandardCharsets.UTF_8);
            try(var db=open();var stmt=db.createStatement()){
                db.setAutoCommit(false);
                for(String sql:ddl.split(";"))if(!sql.isBlank())stmt.execute(sql);
                db.commit();
            }
        }
    }
    @Override boolean sqlite(){return true;}
    @Override Connection open()throws SQLException{return DriverManager.getConnection(url);}

    public static String error(SQLException e){
        if("40001".equals(e.getSQLState())||"28000".equals(e.getSQLState()))return MySqlAccounts.error(e);
        return switch(e.getErrorCode()){
            case 5,6 -> "本地存档正被占用，请稍后重试";
            case 11,26 -> "本地数据库损坏，请先备份数据文件";
            case 8,13,14 -> "无法写入本地数据库，请检查磁盘空间和目录权限";
            default -> "本地数据库操作失败，请检查游戏文件（"+e.getErrorCode()+"）";
        };
    }
}
