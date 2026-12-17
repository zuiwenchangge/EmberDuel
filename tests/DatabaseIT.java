package com.it.zuiwen.ui;

import com.it.zuiwen.db.*;
import java.nio.file.*;
import java.sql.*;
import javax.swing.SwingUtilities;
import static com.it.zuiwen.db.Accounts.Result.*;
import static com.it.zuiwen.ui.GamePanel.Screen.*;
import static com.it.zuiwen.ui.Preview.*;

/** 仅用于独立临时实例。分别运行 register 和 login，以验证跨 JVM 登录。 */
public class DatabaseIT {
    static final String NAME="测试旅人";
    static final String PASSWORD="test123";
    public static void main(String[] args)throws Exception {
        String secret=System.getenv("EMBER_TEST_SECRET");
        if(secret==null || !Path.of("").toAbsolutePath().endsWith("mysql-check"))throw new IllegalStateException();
        int port=Integer.parseInt(System.getenv("EMBER_TEST_PORT"));
        if(port<30000 || port==33060)throw new IllegalArgumentException();
        DbSettings settings=new DbSettings(port,"emberdueltest","embercheck","");
        var store=new MySqlAccounts(settings,secret);
        boolean first=args[0].equals("register");
        if(first)store.setup(true);
        else store.setup(false);
        SwingUtilities.invokeAndWait(()->{
            ui=new GamePanel();
            if(first) {
                snapUnchecked("register");
                check(ui.screen==REGISTER);
                ui.activate(16);ui.port.setText(""+port);ui.dbUser.setText(settings.user());
                ui.database.setText(settings.database());ui.dbPassword.setText(secret);
                ui.createDatabase=false;ui.remember=true;ui.activate(17);awaitForm(ui);
                if(ui.screen!=REGISTER)throw new AssertionError(ui.message);
                ui.name.setText(NAME);ui.pass.setText(PASSWORD);ui.again.setText(PASSWORD);
                ui.phone.setText("10000000000");
            } else {
                ui.activate(7);ui.name.setText(NAME);ui.pass.setText(PASSWORD);ui.code.setText(ui.codeText);
            }
            ui.submit();awaitForm(ui);
            if(ui.screen!=(first?LOGIN:JOBS))throw new AssertionError(ui.message);
        });
        check(!Files.readString(DbSettings.FILE).contains(secret));
        check(store.login(NAME,"wrong001".toCharArray())==WRONG_PASSWORD);
        check(store.login("没注册用户",PASSWORD.toCharArray())==UNKNOWN);
        check(store.register(NAME,PASSWORD.toCharArray(),"10000000000")==DUPLICATE);
        check(store.login(NAME,PASSWORD.toCharArray())==SUCCESS);
        if(!first) {
            check(store.register("另一个测试",PASSWORD.toCharArray(),"10000000000")==REGISTERED);
            try(var c=DriverManager.getConnection("jdbc:mysql://127.0.0.1:"+port+"/emberdueltest?sslMode=REQUIRED",settings.user(),secret);
                    var stmt=c.createStatement()) {
                try(var r=stmt.executeQuery("SELECT COUNT(DISTINCT password_hash),COUNT(DISTINCT password_salt) FROM ember_accounts WHERE username IN ('测试旅人','另一个测试')")) {
                    check(r.next()&&r.getInt(1)==2&&r.getInt(2)==2);
                }
                check(store.lookup("没注册用户")==UNKNOWN && store.lookup(NAME)==FOUND);
                check(store.reset(NAME,"10000000001","new456".toCharArray())==WRONG_PHONE);
                check(store.login(NAME,PASSWORD.toCharArray())==SUCCESS);
                check(store.verifyPhone(NAME,"10000000000")==PHONE_OK);
                SwingUtilities.invokeAndWait(()->{
                    ui.showScreen(LOGIN);ui.activate(26);ui.submit();awaitForm(ui);
                    check(ui.screen==PHONE);
                    ui.phone.setText("10000000000");ui.submit();awaitForm(ui);check(ui.screen==GamePanel.Screen.RESET);
                    ui.pass.setText("new456");ui.again.setText("new456");ui.submit();awaitForm(ui);
                    check(ui.screen==LOGIN && ui.message.contains("已修改"));
                });
                check(store.login(NAME,PASSWORD.toCharArray())==WRONG_PASSWORD);
                check(store.login(NAME,"new456".toCharArray())==SUCCESS);
                // 此处仅在隔离测试库模拟 1.2 版表结构，验证老账号迁移。
                stmt.executeUpdate("ALTER TABLE ember_accounts DROP COLUMN phone_hash");
                store.setup(false);
                check(store.lookup(NAME)==NO_PHONE);
                check(store.bind(NAME,"10000000000")==WRONG_PASSWORD);
                check(store.login(NAME,"new456".toCharArray())==NEED_BIND);
                check(store.bind(NAME,"10000000000")==SUCCESS);
                check(store.login(NAME,"new456".toCharArray())==SUCCESS);
                check(store.verifyPhone(NAME,"10000000000")==PHONE_OK);
                stmt.executeUpdate("UPDATE ember_accounts SET enabled=0 WHERE username='测试旅人'");
                check(store.reset(NAME,"10000000000",PASSWORD.toCharArray())==DISABLED);
                check(store.login(NAME,PASSWORD.toCharArray())==DISABLED);
                stmt.executeUpdate("SHUTDOWN");
            }
        }
        System.out.println("MySQL "+args[0]+" PASS");
    }
    private static void snapUnchecked(String label) {
        frame(960);
        try{javax.imageio.ImageIO.write(frame(960),"png",new java.io.File("first-"+label+".png"));}
        catch(Exception ex){throw new RuntimeException(ex);}
    }
}

