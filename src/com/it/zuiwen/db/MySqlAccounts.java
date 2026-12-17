package com.it.zuiwen.db;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.*;

/** 每次操作单独连接，数据库由本机现有 MySQL 服务管理。 */
public final class MySqlAccounts extends JdbcAccounts {
    @Override Connection open()throws SQLException{return connect(config.database());}
    @Override boolean sqlite(){return false;}
    private final DbSettings config;
    private final String secret;

    public MySqlAccounts(DbSettings config, String secret) {
        this.config = config;
        this.secret = secret;
    }

    private Connection connect(String database) throws SQLException {
        String url = "jdbc:mysql://127.0.0.1:" + config.port() + "/" + database
                + "?sslMode=REQUIRED&connectTimeout=4000&socketTimeout=8000&characterEncoding=UTF-8";
        return DriverManager.getConnection(url, config.user(), secret);
    }

    /** 旧表仅追加可空列，老玩家用原密码登录后可补绑。 */
    public void setup(boolean createDatabase) throws SQLException, IOException {
        String db = config.database();
        try (Connection c = connect(db)) {
            ensureTable(c);
        } catch (SQLException e) {
            if (!createDatabase || e.getErrorCode()!=1049) throw e;
            try (Connection c=connect(""); Statement stmt=c.createStatement()) {
                // DbSettings 已将库名限制为字母、数字和下划线。
                stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS `" + db + "` DEFAULT CHARACTER SET utf8mb4");
            }
            try (Connection c=connect(db)) { ensureTable(c); }
        }
    }

    private void ensureTable(Connection c) throws SQLException, IOException {
        String check="SELECT id,username,enabled,password_salt,password_hash,iterations,created_at "
                + "FROM ember_accounts WHERE 1=0";
        try (Statement stmt=c.createStatement()) {
            try {
                stmt.executeQuery(check).close();
            } catch (SQLException e) {
                if (e.getErrorCode()!=1146) throw e;
                try (var sql = MySqlAccounts.class.getResourceAsStream("/db/accounts.sql")) {
                    if (sql == null) throw new IOException("缺少建表文件");
                    stmt.executeUpdate(new String(sql.readAllBytes(), StandardCharsets.UTF_8));
                }
                stmt.executeQuery(check).close();
            }
            try {
                stmt.executeQuery("SELECT phone_hash FROM ember_accounts WHERE 1=0").close();
            } catch (SQLException e) {
                if (e.getErrorCode()!=1054) throw e;
                try {
                    stmt.executeUpdate("ALTER TABLE ember_accounts ADD COLUMN phone_hash BINARY(48) NULL");
                } catch (SQLException race) {
                    if (race.getErrorCode()!=1060) throw race;
                }
            }
            ensure(stmt,"saves","account_id,slot,revision,job,chapter,floor_no,wins,payload,updated_at");
            ensure(stmt,"runs","account_id,run_seed,job,best_wins");
            ensure(stmt,"battles","id,account_id,run_seed,battle_no,won,foe,rounds,hp,max_hp,finished_at");
            ensure(stmt,"achievements","account_id,badge,unlocked_at");
            ensure(stmt,"collection","account_id,entry_key,best_level");
        }
    }

    private static void ensure(Statement stmt,String table,String columns)throws SQLException,IOException{
        String check="SELECT "+columns+" FROM ember_"+table+" WHERE 1=0";
        try{
            stmt.executeQuery(check).close();
        }catch(SQLException e){
            if(e.getErrorCode()!=1146)throw e;
            try(var sql=MySqlAccounts.class.getResourceAsStream("/db/"+table+".sql")){
                if(sql==null)throw new IOException("缺少建表文件 "+table);
                stmt.executeUpdate(new String(sql.readAllBytes(),StandardCharsets.UTF_8));
            }
            stmt.executeQuery(check).close();
        }
    }

    public static String error(SQLException e) {
        if("40001".equals(e.getSQLState()))return "存档已在其他窗口更新，请重新读档";
        if("28000".equals(e.getSQLState())&&e.getErrorCode()==0)return "账号已停用或登录已失效，请重新登录";
        return switch (e.getErrorCode()) {
            case 1045 -> "MySQL 用户名或密码有误，请检查连接设置";
            case 1044, 1142, 1143 -> "MySQL 权限不足，请检查建表、ALTER 和读写权限";
            case 1049, 1146 -> "数据库或游戏表不存在，请重新配置 MySQL";
            case 1054 -> "游戏表结构不兼容，请检查账号、存档和战绩表";
            default -> e.getSQLState()!=null && e.getSQLState().startsWith("08")
                    ? "连接失败，请检查 MySQL 服务、端口和 TLS 设置"
                    : "MySQL 操作失败，请检查设置（"+e.getErrorCode()+"）";
        };
    }
}
