package com.it.zuiwen.domain;

import java.util.Random;

public class User {
    //id，用户名，密码，状态
    private String id;
    private String username;
    private String password;
    private String phone;
    private boolean status;

    public User() {
        //调用creatID方法，设置id
        id=createID();
        //修改status的值，表示用户状态为可用
        status=true;
    }

    public User(String username, String password) {
        id=createID();
        this.username = username;
        this.password = password;
        status=true;
    }

    //用户无法设置，是自动生成的，格式为：heima+5位数字的随机数
    public String createID(){
        StringBuilder sb=new StringBuilder("heima");

        Random r=new Random();
        for (int i=0;i<5;i++) {
            int num=r.nextInt(10);
            sb.append(num);
        }

        return sb.toString();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public String getPhone() { return phone; }

    public void setPhone(String phone) {
        if (!validPhone(phone)) throw new IllegalArgumentException("手机号应为 1 开头的 11 位数字");
        this.phone = phone;
    }

    public static boolean validPhone(String phone) {
        return phone != null && phone.matches("1[0-9]{10}");
    }

    public void setPassword(String password) {
        this.password = password;
    }

    //boolean status
    public boolean isStatus() {
        return status;
    }

    public void setStatus(boolean status) {
        this.status = status;
    }
}
