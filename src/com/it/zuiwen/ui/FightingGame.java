package com.it.zuiwen.ui;

import com.it.zuiwen.domain.EnemyCharater;
import com.it.zuiwen.domain.HeroCharater;

import java.util.ArrayList;
import java.util.Random;
import java.util.Scanner;

import static java.lang.System.exit;

public class FightingGame {

    //启动游戏
    public void GameStart(String username) {

        //1.显示游戏的标题
        System.out.println("╔════════════════════════════════════════╗");
        System.out.println("    🎮" + username + "欢迎来到文字格斗游戏 🎮   ");
        System.out.println("╚════════════════════════════════════════╝");

        //2.创建玩家角色（名字+属性分配）
        HeroCharater player = createCharacter(username);

        //3.显示玩家角色信息
        System.out.println("角色创建成功");
        System.out.println("\uD83C\uDF1F 初始属性:"+player.show());
        System.out.println("\uD83C\uDF1F 拥有的技能:"+player.showSkill());
        System.out.println("═══════════════════════════════════════");

        //4.创建多个敌人列表
        // name     hp      atk     def     skill
        // 初级战士  80       15      10      猛击
        // 敏捷刺客  60      20       5       快速攻击
        // 重装坦克 120     10      20      防御姿态
        // 神秘法师  70      25       8       火球术（180%伤害）
        ArrayList<EnemyCharater> enemyList = new ArrayList<>();
        enemyList.add(new EnemyCharater("初级战士", 80, 15, 10, "猛击"));
        enemyList.add(new EnemyCharater("敏捷刺客", 60, 20, 5, "快速攻击"));
        enemyList.add(new EnemyCharater("重装坦克", 120, 10, 20, "防御姿态"));
        enemyList.add(new EnemyCharater("神秘法师", 70, 25, 8, "火球术（180%伤害）"));

        //5.准备战斗
        int count=1;//记录战斗的轮数
        int wins=0;//记录玩家的胜利次数

        //游戏当中，依次与敌人战斗，直到玩家死亡
        //循环表示
        while(player.isAlive()){


            //5.1 重置敌人的属性，敌人属性每场HP+10, ATK+3, DEF+2（敌人：越来越打）（第二场的时候）
            if(wins!=0){
                //获取每个敌人的信息，属性点增加
                for (int i = 0; i < enemyList.size(); i++) {
                    EnemyCharater enemy = enemyList.get(i);
                    enemy.maxHP += 10;
                    enemy.HP=enemy.maxHP;
                    enemy.attack += 3;
                    enemy.defense += 2;
                    //每场战斗前，如果有减伤的buff则需要清空
                    enemy.defending=false;
                }
            }

            //5.2 随机选择敌人(Random)
            Random r=new Random();
            int index=r.nextInt(enemyList.size());
            EnemyCharater enemy = enemyList.get(index);

            //5.3 战斗开始
            System.out.println("-----------------------------------------");
            System.out.println("⚔️ 第 " + count + " 场战斗开始！对手: " +enemy.show());

            //跟当前敌人是第几回合
            int round=1;
            while(player.isAlive()){
                //显示双方的状态（血条）
                System.out.println("-----------------------------------------");
                System.out.println("⚔️第"+round+"回合开始！ ");

                //打印敌我双方的血条
                System.out.println(getHealthBar(player.name,player.HP,player.maxHP));
                System.out.println(getHealthBar(enemy.name,enemy.HP,enemy.maxHP));

                //5.4玩家的回合:(选择行动)
                playerTurn(player,enemy);
                enemy.defending=false; // 玩家行动结束，本轮防御到期

                //5.5判断敌人是否死亡
                if(!enemy.isAlive()){
                    System.out.println("🎉 恭喜你击败了 " + enemy.name + "，获得胜利！");
                    wins++;
                    break;
                }

                //5.6敌人回合：选择行动（ 50%的几率普通攻击 / 50%的几率技能攻击 / 不同的敌人采取不同的技能进行攻击）
                enemyTurn(enemy,player);

                //5.7判断玩家是否死亡
                if(!player.isAlive()){
                    System.out.println("GAME OVER！你被敌人击败了！");
                    break;//战斗停止
                }

                //如果玩家没有被击败，回合数+1,继续下一回合
                round++;
            }

            //5.8跟一个敌人战斗结束
            if(player.isAlive()){
                //计算玩家要恢复多少血
                int healHP=r.nextInt(20,41);
                //恢复血量
                player.heal(healHP);

                //提示
                //🎉 你击败了 敏捷刺客！
                //💚 战斗结束！你恢复了 36 点生命值
                //🏆 当前胜场: 1
                System.out.println("🎉 你击败了 " + enemy.name + "！");
                System.out.println("💚 战斗结束！你恢复了 " + healHP + " 点生命值");
                System.out.println("🏆 当前胜场: " + wins);
                System.out.println("═══════════════════════════════════════");
            }

            //5.9每战斗三场，属性增加
            if(player.isAlive() && wins % 3 == 0 && wins != 0){
                System.out.println("🎉 恭喜你，每战斗三场，属性增加！");
                //提升最大生命值
                player.maxHP += 30;
                //提升攻击力
                player.attack += 5;
                //提升防御力
                player.defense += 3;
                //提示
                System.out.println("最大生命值提升30，攻击力提升5，防御力提升3");
                System.out.println("当前属性：" + player.show());
                System.out.println("═══════════════════════════════════════");
            }

            //5.10询问玩家是否继续
            if(player.isAlive()){
                System.out.println("是否继续游戏？(y/n)");
                Scanner sc = new Scanner(System.in);
                String choice = sc.next();
                if (choice.equalsIgnoreCase("y")) {
                    //战斗继续
                    count++;
                    continue;
                } else {
                    System.out.println("游戏结束，感谢游玩！");
                    break;
                }
            }


        }

        //6.游戏最终结算
        System.out.println("═══════════════════════════════════════");
        System.out.println("游戏结束，感谢游玩！");
        System.out.println("总胜场:"+"🏆 " + wins);

    }

    //定义一个方法打印敌我双方的血条
    public String getHealthBar(String name, int HP, int maxHP) {
        int barLength = 20; // 血条长度

        //计算当前血量占总血量的比例
        int filed = (int) (HP * 1.0 / maxHP * barLength);

        StringBuilder sb = new StringBuilder();
        sb.append(name).append(" :[");

        //利用循环拼接方块和空格
        for (int i = 0; i < barLength; i++) {
            if (i < filed) {
                sb.append("█"); // 血量部分
            } else {
                sb.append(" "); // 空白部分
            }
        }
        // ] 100/100 HP
        sb.append("] ").append(HP).append("/").append(maxHP).append(" HP");
        return sb.toString();
    }

    //作用：创建玩家角色
    //返回值：创建好的玩家角色
    public HeroCharater createCharacter(String username) {
        //创建玩家角色
        System.out.println(username + "，请创建你的角色：");

        //1.分配属性点（力量、敏捷、智力）
        int points=20;
        System.out.println("请为你的角色分配属性点（总共20点）：");
        System.out.println("1.生命值（每点 + 10HP）：");
        System.out.println("2.攻击力（每点 + 2ATK）：");
        System.out.println("3.防御力（每点 + 1DEF）：");

        Scanner sc = new Scanner(System.in);

        //定义数组把提示语句储存起来
        String[] prompts = {
                "生命值",
                "攻击力",
                "防御力"
        };
        //定义数组把属性点储存起来
        int[] attributes = new int[3];

        //利用一个循环来分配属性点
        for (int i = 0; i < prompts.length; i++) {
            System.out.println("分配点数到" + prompts[i]+"（剩余点数：" + points + "）：");
            //键盘录入属性点数
            int input= sc.nextInt();

            //判断输入的点数是否合法
            while (input < 0 || input > points) {
                System.out.println("输入的点数不合法，请重新输入（剩余点数：" + points + "）：");
                input = sc.nextInt();
            }
            attributes[i] = input;
            points -= input;
        }

        //已经知道了用户分配的属性点数，计算最终的属性值

        //创建玩家角色对象
        HeroCharater player = new HeroCharater(
                username,
                100+attributes[0] * 10, //生命值
                10+attributes[1] * 2,  //攻击力
                0+attributes[2] * 1   //防御力
        );

        //添加玩家的技能
        player.skillList.add("普通攻击");
        player.skillList.add("强力攻击");
        player.skillList.add("生命汲取");


        //2.确认角色信息
        return player;
    }

    //玩家回合:选择行动
    //我打电脑
    public void playerTurn(HeroCharater player, EnemyCharater enemy) {
        System.out.println("===== 你的回合 =====");
        System.out.println("请选择你的行动：");
        System.out.println("1. 普通攻击");
        System.out.println("2. 强力攻击");
        System.out.println("3. 生命汲取");
        Scanner sc = new Scanner(System.in);
        String choice = sc.next();
        switch (choice) {
            case "1":
                System.out.println("1. 普通攻击");
                //我方的攻击力-对方的防御力=伤害
                int damage1 = calculateDamage(player.attack, enemy.defense);
                //⚔️你对谁使用了普通攻击，造成了多少点伤害
                System.out.println("⚔️你对" + enemy.name + "使用了普通攻击，造成了" + damage1 + "点伤害");
                //敌人扣血
                enemy.takeDamage(damage1);
                break;
            case "2":
                if(player.HP>10){
                    System.out.println("2.强力攻击");
                    //消耗我方10点生命
                    player.takeDamage(10);
                    //计算我方的技能造成了多少伤害
                    int damage2 = calculateDamage((int) (player.attack * 1.8), enemy.defense);
                    //💥 消耗10HP，你对 敏捷刺客 使用了强力一击，造成 31 点伤害！
                    System.out.println("💥你对" + enemy.name + "使用了强力攻击，造成了" + damage2 + "点伤害");
                    //敌人扣血
                    enemy.takeDamage(damage2);
                }
                else{
                    System.out.println("⚠️你的生命值不足，无法使用强力攻击");
                }
                break;
            case "3":
                if(player.HP>10){
                    System.out.println("3.生命汲取");
                    //消耗我方10点生命
                    player.takeDamage(10);
                    //计算我方的技能恢复的血量
                    Random r=new Random();
                    int healHP=r.nextInt(21);//随机生成0-20的血量
                    //真正给我方恢复血量
                    player.heal(healHP);
                    //💚 消耗10HP，你对 敏捷刺客 使用了生命汲取并恢复了 12 点生命值！
                    System.out.println("💚你对" + enemy.name + "使用了生命汲取，恢复了" + healHP + "点生命值");
                }
                else{
                    System.out.println("⚠️你的生命值不足，无法使用生命汲取");
                }
                break;
            default:
                System.out.println("没有这个操作，默认使用普通攻击");
                break;
        }
    }

    //作用：用来计算双方战斗时的伤害
    public int calculateDamage(int attackerAttack, int defenderDefense) {
        //伤害计算公式：攻击力-防御力=伤害
        int damage = attackerAttack - defenderDefense;
        if (damage < 1) {
            damage = 1; // 最低伤害为1
        }
        return damage;
    }

    //敌人的回合
    public void enemyTurn(EnemyCharater enemy, HeroCharater player) {
        System.out.println("====="+ enemy.name + "=====");
        String action="普通攻击";

        //几率计算
        Random r = new Random();
        int choice = r.nextInt(10) ; // 随机生成0-10的数字
        if(choice>=5){
            action=enemy.skill;
        }

        //根据不同的情况，采取不同的攻击手段
        switch (action){
            case "普通攻击":
                System.out.println("敌人采取了普通攻击");
                int damage1=calculateDamage(enemy.attack,player.defense);
                //提示
                System.out.println("⚔️" + enemy.name + "对你使用了普通攻击，造成了" + damage1 + "点伤害");
                break;

            case "猛击":
                System.out.println("当前的战士采用了猛击");
                int damage2=calculateDamage((int)(enemy.attack*1.5),player.defense);
                System.out.println("💥" + enemy.name + "对你使用了猛击，造成了" + damage2 + "点伤害");
                break;

            case "快速攻击":
                System.out.println("当前的刺客采取了快速攻击");
                int damage3=0;
                for (int i = 0; i < 2; i++) {
                    int temp= calculateDamage(enemy.attack/2,player.defense);
                    damage3+=temp; // 累加伤害
                }
                System.out.println("💨" + enemy.name + "对你使用了快速攻击，造成了" + damage3 + "点伤害");
                player.takeDamage(damage3);
                break;

            case "防御姿态":
                System.out.println("当前的坦克采取了防御姿态");
                //修改变量defending为true
                enemy.defending = true;
                System.out.println("🛡️" + enemy.name + "进入了防御姿态，减少了50%的伤害");
                enemy.takeDamage(calculateDamage(enemy.attack, player.defense));
                break;

            case "火球术":
                System.out.println("当前的法师采取了火球术");
                int damage4=calculateDamage((int)(enemy.attack*1.8),player.defense);
                System.out.println("🔥" + enemy.name + "对你使用了火球术，造成了" + damage4 + "点伤害");
                player.takeDamage(damage4);
                break;
        }
    }
}
