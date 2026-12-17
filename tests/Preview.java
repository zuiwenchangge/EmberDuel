package com.it.zuiwen.ui;

import javax.imageio.ImageIO;
import javax.swing.SwingUtilities;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.Random;
import com.it.zuiwen.db.Accounts;
import com.it.zuiwen.domain.Consumable;
import com.it.zuiwen.domain.User;
import static com.it.zuiwen.ui.GamePanel.Screen.*;

public class Preview {
    static GamePanel ui;
    static GamePanel example() {
        return example(8);
    }
    static GamePanel example(long seed) {
        // 仅截图与录制使用本地测试替身，避免在玩家的数据库中创建演示账号。
        return new GamePanel(new Random(seed),new Accounts() {
            public Result register(String name,char[] password,String phone){return Result.REGISTERED;}
            public Result lookup(String name){return name.equals("落日旅人")?Result.FOUND:Result.UNKNOWN;}
            public Result verifyPhone(String name,String phone){return phone.equals("10000000000")?Result.PHONE_OK:Result.WRONG_PHONE;}
            public Result reset(String name,String phone,char[] password){return Result.RESET;}
            public Result bind(String name,String phone){return Result.SUCCESS;}
            public Result login(String name,char[] password){return Result.SUCCESS;}
        });
    }
    static void awaitForm(GamePanel panel) {
        if(!panel.busy)return;
        var loop=Toolkit.getDefaultToolkit().getSystemEventQueue().createSecondaryLoop();
        var poll=new javax.swing.Timer(10,e->{if(!panel.busy)loop.exit();});
        poll.start();loop.enter();poll.stop();
    }
    static BufferedImage frame(int width) {
        ui.setSize(width,width*9/16);
        ui.doLayout();
        BufferedImage b=new BufferedImage(width,width*9/16,BufferedImage.TYPE_INT_RGB);
        Graphics2D g=b.createGraphics();
        ui.paint(g);g.dispose();
        return b;
    }
    static void snap(String name,int width)throws IOException {
        ImageIO.write(frame(width),"png",new File("evidence/"+name+".png"));
    }
    static void click(int x,int y) {
        ui.dispatchEvent(new MouseEvent(ui,MouseEvent.MOUSE_PRESSED,0,0,x,y,1,false,MouseEvent.BUTTON1));
        if(ui.raid.held>=0)ui.dispatchEvent(new MouseEvent(ui,MouseEvent.MOUSE_RELEASED,0,0,x,y,1,false,MouseEvent.BUTTON1));
    }
    static void clickButton(int id){
        Rectangle r=ui.buttons.get(id);
        check(r!=null);
        click((int)(r.getCenterX()*ui.getWidth()/1440),(int)(r.getCenterY()*ui.getHeight()/810));
    }
    static void check(boolean cond){if(!cond)throw new AssertionError();}
    static void allocate(int life,int attack,int defense) {
        check(ui.screen==STATS && ui.leftover()==20);
        for(int i=0;i<life;i++)ui.activate(21);
        for(int i=0;i<attack;i++)ui.activate(23);
        for(int i=0;i<defense;i++)ui.activate(25);
        check(ui.leftover()==0);
        ui.activate(12);
        check(ui.screen==ROUTE);if(ui.chronicle.playing())ui.key(KeyEvent.VK_SPACE);ui.activate(35);
        check(ui.screen==PLAY);
    }
    static void test() throws Exception {
        ui=example();
        check(ui.screen==REGISTER && ui.d==null && ui.name.isVisible() && ui.again.isVisible());
        ui.key(KeyEvent.VK_ESCAPE);ui.key(KeyEvent.VK_1);check(ui.screen==LOGIN);
        ui.key(KeyEvent.VK_2);check(ui.screen==REGISTER);
        snap("register",1440);snap("register-small",960);
        click(724,464);check(ui.screen==DATABASE);
        snap("database",960);ui.key(KeyEvent.VK_ESCAPE);frame(960);
        click(647,424);check(ui.screen==LOGIN);
        ui.key(KeyEvent.VK_ESCAPE);check(ui.screen==REGISTER);
        ui.submit();check(!ui.message.isEmpty());
        ui.name.setText("落日旅人");ui.pass.setText("abc123");ui.again.setText("abc123");
        for(String value:new String[]{"","1234567890","22345678901","1abcdefghij","123456789012","1１２３４５６７８９０"}) {
            check(!User.validPhone(value));
            ui.phone.setText(value);ui.submit();check(!ui.busy&&ui.screen==REGISTER);
        }
        ui.phone.setText("10000000000");
        frame(960);click(724,377);awaitForm(ui);check(ui.screen==LOGIN);snap("login",960);
        check(!ui.phone.isVisible());
        click(801,424);check(ui.screen==FIND);snap("find",960);
        ui.name.setText("无名旅人");ui.submit();awaitForm(ui);check(ui.message.contains("未注册"));
        ui.name.setText("落日旅人");ui.submit();awaitForm(ui);check(ui.screen==PHONE);snap("phone",960);
        ui.phone.setText("10000000001");ui.submit();awaitForm(ui);check(ui.screen==PHONE);
        ui.phone.setText("10000000000");ui.submit();awaitForm(ui);check(ui.screen==RESET);snap("reset",960);
        ui.pass.setText("abc123");ui.submit();check(ui.screen==RESET && !ui.busy);
        ui.again.setText("abc123");ui.submit();awaitForm(ui);check(ui.screen==LOGIN);frame(960);
        ui.pass.setText("abc123");ui.code.setText("x");ui.submit();check(ui.screen==LOGIN && ui.d==null);
        ui.code.setText(ui.codeText);click(724,377);awaitForm(ui);
        check(ui.screen==HOME);ui.activate(11);
        check(ui.screen==JOBS);snap("jobs",1440);snap("jobs-small",960);clickButton(43);
        check(ui.screen==STATS && ui.leftover()==20 && ui.d==null);
        snap("stats",960);check(!ui.buttons.containsKey(12));
        clickButton(21);check(ui.leftover()==19 && ui.points[0]==1);
        frame(960);clickButton(20);check(ui.leftover()==20);
        ui.key(KeyEvent.VK_ESCAPE);check(ui.screen==JOBS);
        ui.key(KeyEvent.VK_ESCAPE);check(ui.screen==HOME && ui.d==null);ui.activate(7);
        ui.pass.setText("abc123");ui.code.setText(ui.codeText);ui.submit();awaitForm(ui);
        check(ui.screen==HOME);ui.activate(11);
        ui.key(KeyEvent.VK_1);
        for(int i=0;i<6;i++)ui.activate(21);
        for(int i=0;i<10;i++)ui.activate(23);
        for(int i=0;i<3;i++)ui.activate(25);
        ui.activate(12);check(ui.screen==STATS && ui.d==null && ui.leftover()==1);
        ui.activate(25);ui.activate(21);check(ui.leftover()==0 && ui.points[0]==6);
        snap("allocated",1440);clickButton(12);
        check(ui.screen==ROUTE&&ui.chronicle.playing());ui.key(KeyEvent.VK_SPACE);snap("tower",1440);ui.key(KeyEvent.VK_1);
        check(ui.screen==PLAY && ui.intro && ui.d.hero.name.equals("落日旅人"));
        ui.tick(410);snap("intro",960);
        ui.tick(800);snap("battle",1440);
        ui.key(KeyEvent.VK_RIGHT);check(ui.focus==0);snap("small",960);
        click(480,453);check(ui.acting&&ui.card==1);
        ui.tick(320);snap("strike",960);
        check(ui.d.enemy.HP==36&&ui.d.hero.HP==150&&ui.d.hero.mp==40);
        ui.key(KeyEvent.VK_3);check(ui.card==1);
        ui.tick(1250);check(ui.d.round==2&&ui.d.hero.HP<150);
        ui.key(KeyEvent.VK_2);ui.tick(800);check(ui.acting);ui.tick(400);check(ui.screen==WIN);snap("win",960);
        check(ui.d.hero.mp==45);
        ui.key(KeyEvent.VK_ENTER);check(ui.screen==ROUTE);snap("fork",960);
        clickButton(40);check(ui.tower.phase()==Tower.Phase.EVENT);snap("event",960);
        ui.key(KeyEvent.VK_1);snap("event-result",960);ui.key(KeyEvent.VK_ENTER);
        ui.tick(1200);check(ui.screen==PLAY&&ui.d.wins==1);
        ui.key(KeyEvent.VK_ESCAPE);snap("menu",960);
        ui.activate(6);check(ui.reduced);
        ui.activate(11);check(ui.screen==JOBS);ui.activate(43);check(ui.leftover()==20);
        ui.activate(20);ui.activate(12);check(ui.screen==STATS);
        allocate(5,11,4);check(ui.d.hero.attack==32);
        ui.showScreen(REGISTER);ui.submit();check(!ui.message.isEmpty());
        ui.name.setText("WWWWWWWWWWWWWWWW");ui.phone.setText("10000000000");ui.pass.setText("abc123");ui.again.setText("abc123");ui.submit();awaitForm(ui);
        check(ui.screen==LOGIN);
        ui.pass.setText("abc123");ui.code.setText(ui.codeText);ui.submit();awaitForm(ui);check(ui.screen==HOME);ui.activate(11);
        ui.activate(43);check(ui.screen==STATS);
        allocate(6,10,4);ui.d.hero.HP=10;ui.key(KeyEvent.VK_3);check(ui.d.round==1);
        ui.d.special=true;snap("low",960);
        ui.d.hero.HP=1;ui.d.special=false;ui.key(KeyEvent.VK_1);check(ui.screen==LOSE);
        check(!ui.d.taunt.isBlank()&&!ui.d.rewardPending());snap("defeat",960);
        ui.activate(11);ui.activate(43);allocate(6,10,4);
        for(int i=0;i<4;i++) {
            while(ui.d.foe!=i)ui.d.next();
            ui.d.special=true;
            if(i>0)snap("foe"+i,960);
            int hp=ui.d.hero.HP, enemy=ui.d.enemy.HP;
            int damage=ui.d.counter();
            check(damage==new int[]{18,12,0,41}[i]&&ui.d.hero.HP==hp-damage);
            if(i==2){check(ui.d.enemy.defending && ui.d.damage(0)==5);ui.d.play(0);check(ui.d.enemy.HP==enemy-5&&!ui.d.enemy.defending);}
        }
        ui.d.hero.HP=64;
        for(int i=1;i<=9;i++) {
            int before=ui.d.hero.HP;
            ui.d.enemy.HP=1;
            ui.key(KeyEvent.VK_1);
            check(ui.screen==WIN && ui.d.wins==i && ui.d.hero.HP==before);
            ui.d.advance();
            check(ui.d.wins==i && ui.d.rewardPending()==(i%3==0));
            if(i%3==0) {
                ui.key(KeyEvent.VK_ENTER);ui.key(KeyEvent.VK_ESCAPE);
                check(ui.screen==WIN && ui.d.rewardPending());
                if(i==3) {
                    check(ui.d.hero.maxHP==160 && ui.d.hero.attack==30 && ui.d.restAmount()==48);
                    snap("reward",960);
                    check(!ui.buttons.containsKey(10));
                    click(376,290);
                    ui.d.choose(Duel.Reward.REST);
                    check(ui.d.hero.HP==64 && ui.d.hero.maxHP==190 && ui.d.hero.attack==35 && ui.d.hero.defense==7);
                } else if(i==6) {
                    check(ui.d.restAmount()==57);
                    frame(1440);ui.key(KeyEvent.VK_RIGHT);ui.key(KeyEvent.VK_RIGHT);
                    snap("rest",1440);ui.key(KeyEvent.VK_ENTER);
                    ui.d.choose(Duel.Reward.STRENGTH);
                    check(ui.d.hero.HP==121 && ui.d.hero.maxHP==190 && ui.d.hero.attack==35 && ui.d.hero.defense==7);
                    snap("rest-result",960);
                } else {
                    check(ui.d.restAmount()==5);
                    ui.activate(15);check(ui.d.hero.HP==190);
                }
            } else {
                ui.d.choose(Duel.Reward.REST);check(ui.d.hero.HP==before);
            }
            check(!ui.d.rewardPending());
            ui.key(KeyEvent.VK_ENTER);check(ui.screen==ROUTE);
            // 奖励测试只走普通路线，避免复活精英改变一击结算。
            int option=0;
            if(Duel.isElite(ui.tower.node(i,ui.tower.lane(0)).foe()))option=1;
            ui.key(KeyEvent.VK_1+option);
            if(ui.tower.phase()==Tower.Phase.EVENT){
                int oldHP=ui.d.hero.HP,oldMax=ui.d.hero.maxHP,oldAtk=ui.d.hero.attack,oldDef=ui.d.hero.defense;
                ui.key(KeyEvent.VK_1);ui.key(KeyEvent.VK_ENTER);
                // 在本组奖励单测中隔离随机事件的属性改动。
                ui.d.hero.HP=oldHP;ui.d.hero.maxHP=oldMax;ui.d.hero.attack=oldAtk;ui.d.hero.defense=oldDef;
            }
            check(ui.screen==PLAY);
            if(i==8)ui.d.hero.HP=185;
        }
        testBag();
        System.out.println("PASS");
    }
    static void testBag()throws Exception {
        ui.d=new Duel("落日旅人",new int[]{6,10,4},new Random(0),true);
        var d=ui.d;
        d.hero.HP=90;d.hero.mp=0;d.special=false;
        ui.key(KeyEvent.VK_2);ui.key(KeyEvent.VK_3);
        check(d.round==1 && d.hero.HP==90 && d.enemy.HP==80);
        snap("no-mana",960);click(830,493);check(ui.screen==BAG);snap("empty",960);
        ui.key(KeyEvent.VK_ESCAPE);check(d.round==1);
        for(int i=0;i<5;i++) d.hero.packageList.add(new Consumable(Duel.FOODS.get(i),(i+1)*10));
        d.hero.packageList.add(new Consumable("桃子",10));
        ui.key(KeyEvent.VK_4);snap("bag",960);
        ui.reduced=false;ui.key(KeyEvent.VK_1);ui.tick(350);
        check(d.hero.HP==100&&d.hero.mp==0&&d.countFood(0)==1 && ui.acting);
        snap("eating",960);ui.tick(1200);
        check(d.round==2&&d.hero.HP==89);
        d.hero.HP=157;check(d.useFood(4)==3&&d.hero.HP==160);
        ui.key(KeyEvent.VK_4);ui.key(KeyEvent.VK_2);check(d.countFood(1)==1&&d.round==2);
        ui.key(KeyEvent.VK_ESCAPE);
        d.hero.mp=9;check(!d.playable(1));d.hero.mp=10;d.play(2);check(d.hero.mp==0);
        d.enemy.HP=1;d.play(0);d.advance();check(d.hero.mp==15);
        int drops=0;
        for(int i=0;i<1000;i++) {
            final int roll=i%100;
            Duel game=new Duel("测试玩家",new int[]{6,10,4},new Random(i){
                public int nextInt(int n){return n==100?roll:super.nextInt(n);}
            },true);
            game.enemy.HP=1;game.play(0);game.advance();game.advance();
            check(game.hero.mp==50 && game.hero.packageList.size()==(roll<30?1:0));
            if(game.drop!=null){
                drops++;
                int which=Duel.FOODS.indexOf(game.drop.getName());
                check(which>=0&&game.drop.getNum()==(which+1)*10);
            }
        }
        check(drops==300);
    }
    public static void main(String[] args)throws Exception {
        SwingUtilities.invokeAndWait(()->{
            try {
                if(args.length==1 && args[0].equals("first")) {
                    check(!new File(".local").exists());
                    ui=new GamePanel();
                    check(ui.screen==REGISTER);
                    snap("first-register",960);
                } else test();
            } catch(Exception ex){throw new RuntimeException(ex);}
        });
    }
}
