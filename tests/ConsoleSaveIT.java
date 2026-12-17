import com.it.zuiwen.db.*;
import com.it.zuiwen.ui.*;
import java.util.Scanner;

/** 在 SaveIT 的两个进程之后执行，检查命令行读取图形版进度并再次写入。 */
public class ConsoleSaveIT {
    public static void main(String[] args)throws Exception{
        int port=Integer.parseInt(System.getenv("EMBER_TEST_PORT"));
        String secret=System.getenv("EMBER_TEST_SECRET");
        if(port<30000||port==33060||secret==null)throw new IllegalArgumentException();
        var db=new MySqlAccounts(new DbSettings(port,"emberdueltest","embercheck",""),secret);
        String name="旅人Alpha";
        if(db.login(name,"abc123".toCharArray())!=Accounts.Result.SUCCESS)throw new AssertionError();
        new ConsoleApp(new Scanner("4\n0\n1\n0\n7\n0\n9\n1\n"),db).fight(name);
        var book=new Journal(db.saves(),name);
        book.refresh(true);
        for(var slot:SaveStore.Slot.values()){
            var t=book.load(slot);
            if(t.floor()!=4||t.duel.kit.selected(1)!=Loadout.Skill.ICE)throw new AssertionError();
        }
        System.out.println("PASS console resume, skill switch and both slots");
    }
}
