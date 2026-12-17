package com.it.zuiwen.ui;

import com.it.zuiwen.db.*;
import java.awt.event.KeyEvent;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.sql.SQLException;
import java.util.Arrays;
import javax.swing.SwingUtilities;
import static com.it.zuiwen.db.Accounts.Result.*;
import static com.it.zuiwen.db.SaveStore.Slot.*;
import static com.it.zuiwen.ui.Preview.*;
import static com.it.zuiwen.ui.GamePanel.Screen.*;
import static com.it.zuiwen.ui.SaveTest.*;

/** 使用独立的两个数据库模拟新电脑。文件选择之后的界面流程在离屏绘制中验证。 */
public final class TransferIT {
    static final String FROM="云海来客", TO="暮色旅人", FRESH="铜铃小客";
    static final char[] PASS="abc123".toCharArray();
    static Path home,travel;
    static Journal loginTo(Accounts db,String user)throws Exception{
        check(db.register(user,PASS,"10000000000")==REGISTERED);
        check(db.login(user,PASS)==SUCCESS);
        var j=new Journal(db.saves(),user);j.refresh(true);return j;
    }
    static void badFile(byte[] data)throws IOException{
        Path broken=home.resolve("错误.ember");
        Files.write(broken,data);
        try{TravelFile.read(broken,TO);throw new AssertionError("应拒绝损坏快照");}
        catch(IOException expected){}
    }
    static void verify()throws Exception{
        var db=new SqliteAccounts(home.resolve("source.db"));
        var journal=loginTo(db,FROM);
        var dragon=sample(FROM,29);
        dragon.enter(0);
        var d=dragon.duel;
        d.play(1);d.counter();d.advance();
        check(d.interrupted);
        var stored=SaveGame.capture(dragon);
        journal.write(AUTO,stored);
        journal.exportSlot(AUTO,home.resolve("远征 第三章"));
        byte[] bytes=Files.readAllBytes(travel);
        String content=new String(bytes,StandardCharsets.UTF_8);
        check(!content.contains(FROM)&&!content.contains("10000000000")&&!content.contains("abc123"));
        try{journal.exportSlot(AUTO,travel);throw new AssertionError("不得覆盖同名文件");}
        catch(FileAlreadyExistsException expected){}
        check(Arrays.equals(bytes,Files.readAllBytes(travel)));
        badFile(Arrays.copyOf(bytes,6));
        badFile(Arrays.copyOf(bytes,bytes.length-1));
        badFile(Arrays.copyOf(bytes,bytes.length+1));
        byte[] invalid=bytes.clone();invalid[44]^=1;badFile(invalid);
        invalid=bytes.clone();invalid[7]=5;badFile(invalid);
        invalid=bytes.clone();invalid[8]=80;badFile(invalid);
        badFile(stored.payload());
        var winner=sample(FROM,2);
        winner.enter(winner.lane(0));winner.decide(0);winner.fight();
        do{winner.duel.enemy.HP=1;winner.duel.play(0);}while(winner.duel.enemy.isAlive());
        winner.duel.advance();
        check(winner.duel.rewardPending());
        journal.write(MANUAL,SaveGame.capture(winner));
        var alt=home.resolve("待选奖励.ember");
        journal.exportSlot(MANUAL,alt);
        var target=new SqliteAccounts(home.resolve("target.db"));
        var j=loginTo(target,TO);
        j.write(AUTO,SaveGame.capture(sample(TO,4)));
        var auto=target.saves().read().get(AUTO);
        var staged=j.prepareImport(travel);
        check(!j.exists(MANUAL)&&staged.preview.duel.hero.name.equals(TO));
        Files.write(travel,new byte[]{0});
        staged.confirm(); // 选择后变更源文件不影响已预览内容
        Files.write(travel,bytes);
        var t=j.preview(MANUAL);
        check(t.duel.interrupted&&t.duel.kit.job==d.kit.job&&t.duel.foe==Duel.DRAGON);
        check(Arrays.equals(SaveGame.capture(t,FROM).payload(),stored.payload()));
        check(j.career(0,0).stats().total()==29);
        var stale=new Journal(target.saves(),TO);
        stale.refresh(true);
        var conflict=stale.prepareImport(alt);
        j.prepareImport(travel).confirm();
        try{conflict.confirm();throw new AssertionError("未阻止旧客户端覆盖");}
        catch(SQLException expected){check("40001".equals(expected.getSQLState()));}
        check(j.career(0,0).battles()==0);
        j.prepareImport(alt).confirm();
        j.prepareImport(alt).confirm();
        check(j.load(MANUAL).duel.rewardPending());
        check(j.career(0,0).stats().total()==29&&j.career(0,0).battles()==1);
        var untouched=target.saves().read().get(AUTO);
        check(auto.revision()==untouched.revision()&&Arrays.equals(auto.payload(),untouched.payload()));
        System.out.println("PASS portable files, CRC, version, no account data, rename, auto slot, stale preview, pending reward, repeated import");
    }
    static void key(int k){ui.key(k);awaitForm(ui);}
    static void pick(Path p){ui.transfer.selected(null,p);awaitForm(ui);}
    static void screens()throws Exception{
        var db=new SqliteAccounts(home.resolve("target.db"));
        login(db,TO);
        act(64);
        check(ui.screen==SAVES);
        frame(960);click(111,29);check(ui.transfer.active());
        ui.tick(300);snap("transfer",1440);
        ui.transfer.selected(MANUAL,home.resolve("再次导出"));awaitForm(ui);
        check(Files.exists(home.resolve("再次导出.ember")));
        pick(travel);snap("transfer-confirm",960);
        click(340,485);check(ui.transfer.active()&&ui.journal.preview(MANUAL).duel.wins==3);
        pick(home.resolve("错误.ember"));snap("transfer-invalid",960);
        check(ui.journal.preview(MANUAL).duel.wins==3);
        pick(travel);key(KeyEvent.VK_Y);check(ui.journal.preview(MANUAL).duel.wins==29);
        check(ui.journal.preview(AUTO).duel.wins==4);
        key(KeyEvent.VK_ENTER);check(!ui.transfer.active()&&ui.screen==SAVES);
        check(db.register(FRESH,PASS,"10000000000")==REGISTERED);
        login(db,FRESH);act(11);check(ui.screen==JOBS);
        key(KeyEvent.VK_T);check(ui.transfer.active());
        pick(travel);key(KeyEvent.VK_Y);snap("transfer-done",960);
        key(KeyEvent.VK_ENTER);
        check(ui.screen==SAVES&&!ui.journal.exists(AUTO)&&ui.journal.preview(MANUAL).duel.interrupted);
        System.out.println("PASS graphical preview, cancel, corruption, fresh account, keyboard and confirm");
    }
    public static void main(String[] args)throws Exception{
        if(!DbSettings.HOME.toString().contains("local-it-"))throw new IllegalArgumentException("需要隔离的测试目录");
        home=Files.createTempDirectory(Files.createDirectories(DbSettings.HOME),"transfer-");
        travel=home.resolve("远征 第三章.ember");
        verify();
        SwingUtilities.invokeAndWait(()->{try{screens();}catch(Exception e){throw new RuntimeException(e);}});
    }
}
