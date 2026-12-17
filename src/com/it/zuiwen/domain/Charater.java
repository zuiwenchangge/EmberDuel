package com.it.zuiwen.domain;

public class Charater {
    public String name;
    public int HP;
    public int maxHP;
    public int attack;
    public int defense;

    public Charater() {
    }

    //刚创建人物时，血量是满的

    public Charater(String name, int HP, int attack, int defense) {
        this.name = name;
        this.HP = HP;
        this.maxHP = HP;
        this.attack = attack;
        this.defense = defense;
    }

    //1.判断人物是否死亡
    public boolean isAlive() {
        return this.HP > 0;
    }

    //2.恢复血量
    //amount:恢复的血量
    public void heal(int amount){
        this.HP += amount;
        if(this.HP > this.maxHP){
            this.HP = this.maxHP;
        }
    }

    //3.受到伤害
    public void takeDamage(int damage){
        this.HP -= damage;
        if(this.HP < 0){
            this.HP = 0;
        }
    }

    //4.展示人物信息
    public String show(){
        return name+"[当前生命值：" + this.HP + "/" + this.maxHP + "，攻击力：" + this.attack + "，防御力：" + this.defense+ "]";
    }

}
