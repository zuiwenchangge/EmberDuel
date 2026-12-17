package com.it.zuiwen.domain;

import com.it.zuiwen.domain.Charater;

//敌人游戏人物角色
public class EnemyCharater extends Charater {

    public String skill;
    public boolean defending;//当前人物是否拥有减伤的状态，是则true，否则false

    public EnemyCharater() {
        super();
    }

    public EnemyCharater(String name, int HP, int attack, int defense, String skill) {
        super(name, HP, attack, defense);
        this.skill = skill;
    }

    //重写一下父类的方法


    @Override
    public void takeDamage(int damage) {
        //如果处于减伤状态，则减伤
        //true:减伤，false:不减伤
        if (defending) {
            int temp = damage / 2;
            if(temp>1){
                damage=damage/2;
            }
            else{
                damage=1;
            }
            defending = false;
        }
        //调用父类的方法扣血
        super.takeDamage(damage);
    }
}
