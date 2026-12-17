import com.it.zuiwen.db.*;
import com.it.zuiwen.domain.User;
import com.it.zuiwen.ui.Duel;
import com.it.zuiwen.ui.Tower;
import com.it.zuiwen.ui.Market;
import com.it.zuiwen.ui.Loadout;
import com.it.zuiwen.ui.Login;
import com.it.zuiwen.ui.Journal;
import com.it.zuiwen.ui.SaveGame;
import com.it.zuiwen.db.SaveStore.Slot;
import java.io.IOException;
import java.sql.SQLException;
import java.util.*;
import static com.it.zuiwen.db.Accounts.Result.*;

/** 课设演示入口。与 Swing 共用本地或 MySQL 账号及战斗逻辑。 */
public class ConsoleApp {
    private final Scanner input;
    private final Accounts accounts;
    private final Login checks = new Login();
    private final Map<String,Integer> mistakes = new HashMap<>();

    ConsoleApp(Scanner input, Accounts accounts) {
        this.input=input;
        this.accounts=accounts;
    }

    public static void main(String[] args) {
        Scanner input=new Scanner(System.in);
        boolean local=DbSettings.localMode();
        try {
            if(local){
                System.out.println("本地模式 · SQLite");
                new ConsoleApp(input,new SqliteAccounts(DbSettings.SQLITE)).run();
                return;
            }
            DbSettings config=DbSettings.load(DbSettings.FILE);
            MySqlAccounts db;
            if(config.protectedPassword().isEmpty()) {
                if(System.console()==null) {
                    System.out.println("请在终端运行控制台版，或先在图形版选择记住 MySQL 密码。");
                    return;
                }
                db=new MySqlAccounts(config,new String(System.console().readPassword("本机 MySQL 密码：")));
            } else db=config.reopen();
            db.setup(false);
            new ConsoleApp(input,db).run();
        } catch(IOException|IllegalArgumentException e) {
            System.out.println(local?"无法打开本地数据，请检查目录权限。":"请先在图形版设置本机 MySQL 连接。");
        } catch(SQLException e) {
            System.out.println(local?SqliteAccounts.error(e):MySqlAccounts.error(e));
        } catch(NoSuchElementException e) {
            System.out.println("游戏结束。");
        }
    }

    private String databaseError(SQLException e){
        return accounts instanceof SqliteAccounts?SqliteAccounts.error(e):MySqlAccounts.error(e);
    }

    private String ask(String prompt) {
        System.out.print(prompt);
        return input.nextLine();
    }

    private int number(String prompt,int min,int max) {
        while(true) {
            try {
                int n=Integer.parseInt(ask(prompt).trim());
                if(n>=min && n<=max)return n;
            } catch(NumberFormatException ignored) {}
            System.out.println("请输入 "+min+" 到 "+max+" 的整数。");
        }
    }

    private String phone() {
        while(true) {
            String value=ask("手机号：");
            if(User.validPhone(value))return value;
            System.out.println("请输入以 1 开头的 11 位数字。");
        }
    }

    private char[] newPassword() {
        while(true) {
            String p=ask("新密码：");
            if(!checks.checkLen(p,3,8)||!checks.checkPassword(p)) {
                System.out.println("密码须为 3～8 位字母和数字组合。");
            } else if(!p.equals(ask("确认密码：")))System.out.println("两次密码不一致。");
            else return p.toCharArray();
        }
    }

    void run() throws SQLException {
        while(true) {
            System.out.println("欢迎来到文字格斗游戏");
            int op=number("请选择操作：1登录 2注册 3忘记密码 0退出\n",0,3);
            if(op==0)return;
            String name=ask("用户名：").trim();
            if(op==2) {
                if(!checks.checkLen(name,3,16)||!checks.checkUsername(name)) {
                    System.out.println("用户名须含字母，限 3～16 位字母或数字。");continue;
                }
                User user=new User();
                user.setUsername(name);
                user.setPhone(phone());
                var result=accounts.register(user.getUsername(),newPassword(),user.getPhone());
                System.out.println(result==REGISTERED?"注册成功，请登录。":"用户名已注册。");
            } else if(op==3) {
                var state=accounts.lookup(name);
                if(state!=FOUND) { explain(state);continue; }
                String mobile=phone();
                state=accounts.verifyPhone(name,mobile);
                if(state!=PHONE_OK) { explain(state);continue; }
                state=accounts.reset(name,mobile,newPassword());
                if(state==RESET) {
                    mistakes.remove(name);
                    System.out.println("密码已修改，请重新登录。");
                } else explain(state);
            } else {
                if(mistakes.getOrDefault(name,0)>=3) {
                    System.out.println("密码错误次数过多，请重置密码。");continue;
                }
                String code=Login.getCode();
                if(!code.equals(ask("验证码 "+code+"，请输入："))) {
                    System.out.println("验证码错误。");continue;
                }
                var result=accounts.login(name,ask("密码：").toCharArray());
                if(result==WRONG_PASSWORD)mistakes.merge(name,1,Integer::sum);
                if(result==NEED_BIND) {
                    result=number("旧账号，1补绑手机号 0跳过：",0,1)==1?accounts.bind(name,phone()):SUCCESS;
                }
                if(result!=SUCCESS) {explain(result);continue;}
                mistakes.remove(name);
                fight(name);
            }
        }
    }

    private void explain(Accounts.Result result) {
        System.out.println(switch(result) {
            case UNKNOWN -> "当前用户名未注册";
            case DISABLED -> "账号已禁用";
            case NO_PHONE -> "请先使用原密码登录并补绑手机号";
            case WRONG_PASSWORD -> "密码错误";
            default -> "手机号不匹配";
        });
    }

    private void market(Tower tower,Journal book){
        var shop=new Market(tower);
        if(!shop.open()){System.out.println("首胜后开市");return;}
        while(true){
            System.out.println("狐商夜市   金币 "+tower.duel.gold);
            for(int i=0;i<8;i++){
                var o=shop.offer(i);
                System.out.println((i+1)+" "+(i>=5?"强化 ":"")+o.name()+"  "+o.effect()+"  "+o.price()+" 金币 "+o.blocked());
            }
            int id=number("选择交易，0 返回：",0,8)-1;
            if(id<0)return;
            if(!shop.offer(id).blocked().isEmpty())continue;
            System.out.println(shop.buy(id));save(book,tower,Slot.AUTO);
        }
    }
    private void styles(Tower tower,Journal book){
        var kit=tower.duel.kit;
        System.out.println("当前流派 "+kit.style().title);
        for(int i=0;i<2;i++){
            var s=Loadout.Style.of(kit.job,i);
            System.out.println((i+1)+" "+s.title+"  "+s.rule+"  "+s.combo);
            System.out.println(s.strike.title+"  "+s.strike.description+"  "+s.restore.title+"  "+s.restore.description);
        }
        int id=number("1 / 2 选择流派，3 恢复常规技能，0 返回：",0,3);
        if(id==0)return;
        tower.attune(id==3?Loadout.Style.BASE:Loadout.Style.of(kit.job,id-1));
        save(book,tower,Slot.AUTO);
    }
    private void profile(Tower tower,Journal book) {
        Duel d=tower.duel;
        Loadout kit=d.kit;
        while(true){
            System.out.println(kit.job.title+"  攻击 "+d.attack()+"  防御 "+d.defense());
            for(var item:Loadout.Item.values()){
                if(!kit.owns(item))continue;
                String state=item.relic()?"遗物":(item.ordinal()+1)+" "+Loadout.SLOTS[item.slot()]+(kit.active(item)?" 已穿戴":" 未穿戴");
                System.out.println(state+"  "+item.quality()+" "+kit.label(item)+"  "+item.effect);
            }
            for(int i=0;i<4;i++){
                var skill=kit.job.skill(i);
                String state=kit.selected(1+i/2)==skill?"已携带":kit.unlocked(i)?"可携带":Loadout.unlockAt(i)+" 胜解锁";
                System.out.println((i+7)+"  "+skill.title+"  "+skill.description+"  "+state);
            }
            if(d.seal)System.out.println("余辉印  进食回蓝 5");
            int id=number("1～6 或 13～18 穿戴或卸下装备，7～10 切回常规并换技能，0 返回：",0,18);
            if(id==0)return;
            if(id<=6||id>=13){
                var item=Loadout.Item.values()[id-1];
                if(kit.owns(item))tower.equip(item);
                else System.out.println("尚未获得该装备");
            }else if(kit.unlocked(id-7))tower.selectSkill(id-7);
            else System.out.println("技能尚未解锁");
            save(book,tower,Slot.AUTO);
        }
    }

    private Tower newRun(String name) {
        for(var job:Loadout.Job.values()){
            System.out.println((job.ordinal()+1)+" "+job.title+"  生命 "+job.hp+"  攻击 "+job.atk+"  蓝量 "+job.mp+"  "+job.style);
        }
        var job=Loadout.Job.values()[number("选择职业：",1,3)-1];
        int hp=number("生命投入（剩余 20 点）：",0,20);
        int atk=number("攻击投入（剩余 "+(20-hp)+" 点）：",0,20-hp);
        System.out.println("防御投入 "+(20-hp-atk)+" 点。");
        return new Tower(name,new int[]{hp,atk,20-hp-atk},new Random(),job);
    }

    private boolean save(Journal book,Tower tower,Slot slot) {
        if(slot==Slot.MANUAL && book.exists(slot) && number("覆盖手动档？1确认 0取消：",0,1)==0)return false;
        while(true){
            try{
                book.write(slot,SaveGame.capture(tower));
                for(var badge:book.unlocked())System.out.println("成就解锁 · "+badge.title);
                if(slot==Slot.MANUAL)System.out.println("手动存档已保存。");
                return true;
            }catch(SQLException e){
                System.out.println("未保存，"+databaseError(e));
                if(number("1重试 0跳过本次保存：",0,1)==0)return false;
            }
        }
    }

    void career(Journal book){
        int board=0,history=0;
        while(true){
            try{
                var page=book.career(board,history);
                var s=page.stats();
                System.out.println("===== 旅人战绩 =====");
                System.out.println((page.rank()==0?"暂未上榜":"排名第 "+page.rank()+" 名")+"  单局最高 "+s.best()+"  累计 "+s.total()+" 胜  击败首领 "+s.bosses()+" 次");
                System.out.println("排行榜 · 单局最高胜场（同分并列）");
                for(var r:page.board())System.out.println(r.position()+"  "+r.name()+(r.self()?"（我）":"")+"  最高 "+r.best()+"  累计 "+r.total()+"  首领 "+r.bosses());
                if(page.players()==0)System.out.println("赢得一场战斗即可上榜");
                System.out.println("成就 · 已解锁 "+page.earned().size()+" / "+Career.Badge.values().length);
                for(var b:Career.Badge.values()){
                    var time=page.earned().get(b);
                    System.out.println(b.title+"  "+b.hint+"  "+(time==null?b.value(s)+" / "+b.goal:"已解锁 "+time.toLocalDate()));
                }
                System.out.println("历史战绩 · 共 "+page.battles()+" 场");
                for(var row:page.history()){
                    var b=row.battle();int n=b.number()-1;
                    System.out.println(row.time()+"  "+Loadout.Job.valueOf(row.job()).title+"  第"+(1+n/Tower.FLOORS)+"座 第"+(1+n%Tower.FLOORS)
                            +"层  "+b.foe()+"  "+b.rounds()+"回合  生命 "+b.hp()+"/"+b.maxHP()+(b.won()?"  胜利":"  战败"));
                }
                int op=number("1排行下页 2排行上页 3战绩下页 4战绩上页 0返回：",0,4);
                if(op==0)return;
                if(op==1&&(board+1L)*Career.PAGE<page.players())board++;
                if(op==2&&board>0)board--;
                if(op==3&&(history+1L)*Career.PAGE<page.battles())history++;
                if(op==4&&history>0)history--;
            }catch(SQLException e){System.out.println(databaseError(e));return;}
        }
    }

    void fight(String name) {
        Journal book=new Journal(accounts.saves(),name);
        Tower tower=null;
        try{
            book.refresh(true);
            if(book.raiding()){
                System.out.println("卡牌远征仍在进行。放弃将按阵亡结算，保险箱与投保装备保留。");
                if(number("1 放弃远征并进入经典爬塔  0 保留远征并返回：",0,1)==0)return;
                book.abandonRaid();
            }
            if(book.exists(Slot.AUTO)||book.exists(Slot.MANUAL)){
                for(Slot slot:Slot.values()){
                    Tower t=book.preview(slot);
                    String info=t==null?(book.exists(slot)?"档案损坏或版本不兼容":"空档"):
                        t.duel.kit.job.title+" "+t.region().title+" 第 "+t.chapter()+" 章 第 "+t.floor()+" 层 "+SaveGame.stage(t)+" "+book.time(slot);
                    System.out.println((slot==Slot.AUTO?"1 自动档 ":"2 手动档 ")+info);
                }
                int n;
                do{
                    n=number("选择读档，3新游戏（覆盖自动档） 4战绩与成就 0返回登录：",0,4);
                    if(n==4)career(book);
                }while(n==4);
                if(n==0)return;
                if(n!=3){
                    Slot slot=Slot.values()[n-1];
                    if(book.preview(slot)==null||!book.preview(slot).duel.hero.isAlive()){
                        System.out.println("此档无法继续。");return;
                    }
                    tower=book.load(slot);
                }
            }
        }catch(SQLException e){System.out.println(databaseError(e));return;}
        catch(IOException e){System.out.println("无法读取该存档。");return;}
        if(tower==null)tower=newRun(name);
        save(book,tower,Slot.AUTO);
        Duel d=tower.duel;
        var job=d.kit.job;
        int shown=0;
        while(d.hero.isAlive()) {
            if(tower.phase()==Tower.Phase.MAP){
                if(tower.floor()==1)System.out.println(tower.region().opening);
                System.out.println(tower.region().title+"  第 "+tower.chapter()+" 章  第 "+tower.floor()+" / 10 层    "+d.wins+" 胜   金币 "+d.gold);
                System.out.println(d.hero.show()+" 蓝量 "+d.hero.mp+"/"+d.hero.maxMP);
                for(int i=0;i<tower.routeCount();i++){
                    int lane=tower.lane(i);
                    String route=tower.node(tower.floor()-1,lane).description();
                    int foe=tower.node(tower.floor()-1,lane).foe();
                    if(Duel.isElite(foe))route+="【精英 · "+Duel.rule(foe)+" · 60 金币】";
                    if(Duel.isBoss(foe))route+="【"+tower.region().rule+"】";
                    if(tower.floor()<Tower.FLOORS){
                        var next=new java.util.StringJoiner(" / ");
                        for(int k=0;k<tower.count(tower.floor());k++)
                            if(tower.linked(tower.floor(),lane,k))next.add(tower.node(tower.floor(),k).description());
                        route+=" → "+next;
                    }
                    System.out.println((i+1)+"  "+route);
                }
                int option=number("选择路线，0 调整角色，6 元素觉醒，7 夜市，8 战绩与成就，9 手动保存并返回登录：",0,9)-1;
                if(option==5){styles(tower,book);continue;}
                if(option==6){market(tower,book);continue;}
                if(option==7){career(book);continue;}
                if(option==8){if(save(book,tower,Slot.MANUAL))return;continue;}
                if(option<0){profile(tower,book);continue;}
                if(option>=tower.routeCount())continue;
                tower.enter(tower.lane(option));
                save(book,tower,Slot.AUTO);
            }
            if(tower.phase()==Tower.Phase.EVENT){
                Tower.Event event=tower.current().event();
                System.out.println(event.title+"  "+event.story);
                tower.decide(number("1 "+event.left+"  2 "+event.right+"：",1,2)-1);
                save(book,tower,Slot.AUTO);
            }
            if(tower.phase()==Tower.Phase.RESULT){
                tower.fight();save(book,tower,Slot.AUTO);
            }
            while(shown<d.log.size())System.out.println(d.log.get(shown++));
            if(!d.enemy.isAlive()) {
                if(d.rewardPending()) {
                    d.choose(number("1属性增强 2休息恢复 30% 生命：",1,2)==1?Duel.Reward.STRENGTH:Duel.Reward.REST);
                    System.out.println(d.log.get(shown++));
                    save(book,tower,Slot.AUTO);
                }
                if(d.boss())System.out.println("章节完成！下一章 · "+tower.upcoming().title);
                if(number("1继续 0结束：",0,1)==0)break;
                tower.proceed();save(book,tower,Slot.AUTO);continue;
            }
            System.out.println(d.hero.show()+" 蓝量 "+d.hero.mp+"/"+d.hero.maxMP);
            if(d.boss())System.out.println(tower.region().rule);
            System.out.println(d.enemy.show()+" 对手意图："+d.intent()+"  预计伤害 "+d.threat());
            if(d.kit.style()!=Loadout.Style.BASE){
                System.out.println(d.kit.style().title+"流派  "+d.status());
                for(int card=0;card<3;card++)System.out.println((card+1)+" "+d.hero.skillList.get(card)+"  "+d.preview(card));
            }
            System.out.println("含装备攻击 "+d.attack()+"  防御 "+d.defense());
            int action=number("1 "+job.basic+"("+d.damage(0)+")  2 "+d.hero.skillList.get(1)+"("+d.damage(1)+")  3 "+
                    d.hero.skillList.get(2)+"("+d.healingText()+")  4 使用道具（技能消耗 10HP 和 10MP） 8 战绩与成就 9 手动保存并返回登录：",1,9);
            if(action==8){career(book);continue;}
            if(action==9){if(save(book,tower,Slot.MANUAL))return;continue;}
            if(action>4)continue;
            if(action==4) {
                if(d.hero.packageList.isEmpty()){System.out.println("背包为空");continue;}
                if(d.hero.HP==d.hero.maxHP){System.out.println("生命已满");continue;}
                for(int i=0;i<Duel.FOODS.size();i++)if(d.countFood(i)>0)
                    System.out.println((i+1)+" "+Duel.FOODS.get(i)+" × "+d.countFood(i)+" 生命 +"+((i+1)*10+d.foodBonus()));
                int type=number("选择道具，0返回：",0,5)-1;
                if(type<0||d.countFood(type)==0)continue;
                d.useFood(type);
            } else {
                if(!d.playable(action-1)){System.out.println("生命或蓝量不足");continue;}
                d.play(action-1);
            }
            if(d.enemy.isAlive())d.counter();
            d.advance();
            save(book,tower,Slot.AUTO);
            while(shown<d.log.size())System.out.println(d.log.get(shown++));
        }
        System.out.println("总胜场："+d.wins);
    }
}

