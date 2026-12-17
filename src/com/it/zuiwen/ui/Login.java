
package com.it.zuiwen.ui;

import com.it.zuiwen.domain.User;

import java.util.ArrayList;
import java.util.Random;
import java.util.Scanner;

public class Login {
    //启动方法(这个方法就是登陆注册的主页面)（以控制台展示）
    public void start(){

        ArrayList<User> list=new ArrayList<>();

        System.out.println("欢迎来到系统");

        //ctrl+alt+t  选择对应语句包裹代码
        while (true) {
            System.out.println("╔════════════════════════════════╗");
            System.out.println("    🎮 欢迎来到文字格斗游戏 🎮   ");
            System.out.println("╚════════════════════════════════╝");
            System.out.println("请选择操作：1登录 2注册 3退出");

            Scanner scan=new Scanner(System.in);
            String choice=scan.nextLine();

            switch (choice){
                case "1":
                    login(list);
                    break;              //键盘录入用户信息到容器中判断，是否存在当前的用户名和密码  zhangsan  12345
                case "2":
                    register(list);     //键盘录入用户的信息 ---> 容器  [zhangsan 123]
                    break;
                case "3":
                    System.out.println("退出系统");
                    System.exit(0); //停止虚拟机运行
                    break;
                default:
                    System.out.println("输入有误");
                    break;
            }
        }
    }

    //登录的操作
    public void login(ArrayList<User> list) {
        System.out.println("登录");

        //1.判断用户名是否存在
        //          不存在：提示用户名不存在，返回上一级菜单
        //          存在：禁用，提示联系客服
        //          存在：验证验证码
        //          存在：验证密码(三次)

        //1.键盘录入用户名
        Scanner scan=new Scanner(System.in);
        System.out.println("请输入用户名：");
        String username=scan.nextLine();

        //2.判断用户名是否存在
        if(!contains(username,list)){
            System.out.println("用户名"+username+"未注册,请先注册再登录");
            //如果用户名不存在则返回上一级
            return;
        }

        //3.存在：禁用，联系客服
        //通过username，获取到当前的用户对象，再看账户状态
        int index=findIndex(list,username);
        User u=list.get(index);
        if(!u.isStatus()){
            System.out.println("账户已禁用，请联系客服");
            return;
        }

        //4.让用户继续键盘录入验证码和密码

        //验证密码是否正确
        String rightPassword=u.getPassword();

        for (int i = 0; i < 3; i++) {
            System.out.println("请输入密码：");
            String password=scan.nextLine();

            //每次输入密码的时候，都需要验证验证码
            while (true) {

                //先生成一个正确的验证码
                String correctCode=getCode();
                System.out.println("正确的验证码是："+correctCode);//先生成一个正确的验证码

                System.out.println("请输入验证码：");
                String code=scan.nextLine();

                if(!code.equals(correctCode)){
                    System.out.println("验证码输入错误");
                    continue;
                }
                else{
                    System.out.println("验证码输入正确");
                    break;
                }
            }

            //校验密码
            if(password.equals(rightPassword)){
                System.out.println("登录成功，游戏启动");
                //创建FightingGame对象，启动游戏
                FightingGame fg=new FightingGame();
                fg.GameStart(username);
                break;
            }
            else{
                System.out.println("登录失败，密码输入错误");
                if(i==2){
                    //三次机会用完了
                    System.out.println("三次机会用完了，账户已禁用");
                    u.setStatus(false);
                    return;
                }
                else{
                    //三次机会没用完
                    System.out.println("还有"+(2-i)+"次机会");
                }
            }
        }
    }

    //作用：在集合中找username所在的索引
    public int findIndex(ArrayList<User> list,String username){
        for (int i = 0; i < list.size(); i++) {
            if(list.get(i).getUsername().equals(username)){
                return i;
            }
        }
        return -1;
    }

    //注册的操作
    public void register(ArrayList<User> list){
        System.out.println("注册");
        //什么叫做注册？
        //键盘录入用户名 密码，---> User对象---> 集合

        //1.创建User对象（空参）
        User    u = new User();

        // 2. 键盘录入用户名
        //校验用户名是否符合要求
        //开发细节：
        //          1.再验证数据的时候，先验证格式是否正确，再验证是否唯一
        //          2：先判断异常的数据，剩下来的都是正确的数据（好处；避免if的嵌套）
        Scanner scan=new Scanner(System.in);

        //ctrl+alt+t
        while (true) {
            System.out.println("请输入用户名：");
            String username = scan.next();

            // 1.校验用户名是否唯一
            // 2.校验用户名长度是否在3 ~ 16位
            // 3.校验用户名是否由字母、数字组成，不能是纯数字

            //1.校验用户名长度是否在3 ~ 16位之间
            if(!checkLen(username,3,16)){
                System.out.println("用户名长度必须在3 ~ 16位之间");
                continue;
            }

            //2.校验用户名是否由字母、数字组成，不能是纯数字
            if(!checkUsername(username)){
                System.out.println("用户名格式不正确,用户名必须由字母、数字组成，不能是纯数字");
                continue;
            }

            //3.校验用户名是否唯一
            if(contains(username,list)){
                System.out.println("用户名已存在");
                continue;
            }

            //当代码执行到这里，表示用户名符合要求
            u.setUsername(username);
            break;

        }

        while (true) {
            // 3. 键盘录入密码 I
            //校验密码是否符合要求
            System.out.println("请输入 密码：");
            String password1 = scan.next();
            System.out.println("请再次输入密码：");
            String password2 = scan.next();

            //长度3 ~ 8位
            //只能是字母加数字的组合，不能有其他字母
            if(!checkLen(password1,3,8)){
                System.out.println("密码长度必须在3 ~ 8位之间");
                continue;
            }

            if(!checkPassword(password1)){
                System.out.println("密码格式不正确,密码必须由字母、数字组成，不能是纯数字");
                continue;
            }

            //校验两次输入的密码是否一致
            if(!password1.equals(password2)){
                System.out.println("两次输入的密码不一致");
                continue;
            }

            //当代码执行到这里，表示密码符合要求
            //把密码设置到User对象中
            u.setPassword(password1);
            break;
        }

        //4. 把User对象添加到集合当中
        list.add(u);

        //5.提示成功
        System.out.println("注册成功");

    }

    //作用：统计用户信息中，字母、数字、其他字符的个数
    public int [] getCount(String userInfo){
        int charcount=0;
        int numcount=0;
        int othercount=0;
        for (int i = 0; i < userInfo.length(); i++) {
            char c=userInfo.charAt(i);
            if(Character.isLetter(c)){
                charcount++;
            }else if(Character.isDigit(c)){
                numcount++;
            }else{
                othercount++;
            }
        }
        return new int[]{charcount,numcount,othercount};
    }

    //作用：校验用户名是否符合要求
    //      只能由数字和字母组成，不能是纯数字
    //       zhangsan
    public boolean checkUsername(String username){
        int[] arr=getCount(username);
        return arr[0]>0&&arr[1]>=0&&arr[2]==0;
    }

    public boolean checkPassword(String password){
        int[] arr=getCount(password);
        return arr[0]>0&&arr[1]>0&&arr[2]==0;
    }

    //校验长度
    public boolean checkLen(String s,int minlen,int maxlen){
        if(s.length()>=minlen&&s.length()<=maxlen)  return true;
        return false;
    }

    //作用：判断用户名是否唯一
    public boolean contains(String username,ArrayList<User> list){
        for (User u : list) {
            if(u.getUsername().equals(username)){
                return true;
            }
        }
        return false;
    }

    //作用：生成一个随机的验证码
    public static String getCode(){
        /*
        长度为5
        由4位大写或者小写字母和1位数字组成，同一个字母可重复数字可以出现在任意位置
        比如：aQa1K
         */

        //1.把所有大写字母和小写字母放到一个容器里
        ArrayList<Character>  list = new ArrayList<>();
        for (int i = 0; i < 26; i++) {
            list.add((char)('a'+i));
            list.add((char)('A'+i));
        }

        //2.从集合当中随机抽取字母（4次）
        StringBuilder sb=new StringBuilder();
        Random r=new Random();
        for (int i = 0; i < 4; i++) {
            //随机获得一个索引
            int index=r.nextInt(52);
            char c = list.get(index);
            sb.append(c);
        }

        //3.生成一个随机的数字
        int num=r.nextInt(10);
        sb.append(num);

        //4.数字的位置是任意的
        //先把sb变成字符串，再调用toCharArray方法，变成字符数组
        char[] arr = sb.toString().toCharArray();
        //把最大索引上的数据和随机索引上的数据进行交换
        int i=r.nextInt(arr.length);
        //交换
        //最大索引
        int maxIndex=arr.length-1;
        char temp = arr[maxIndex];
        arr[maxIndex] = arr[i];
        arr[i] = temp;

        //5.把字符数组变成字符串
        String code=new String(arr);

        return code;
    }
}
