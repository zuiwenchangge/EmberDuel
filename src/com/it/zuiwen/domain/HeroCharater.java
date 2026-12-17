package com.it.zuiwen.domain;

import java.util.ArrayList;

//我方游戏角色
public class HeroCharater extends Charater {
    public ArrayList<String> skillList;
    public int maxMP = 50;
    public int mp = maxMP;
    public final ArrayList<Consumable> packageList = new ArrayList<>();


    //顺手把集合的对象也创建了
    //好处：外界要给我方角色添加技能时，无需考虑集合，直接add即可
    public HeroCharater() {
        super();
        skillList = new ArrayList<>();
    }

    public HeroCharater(String name, int HP, int attack, int defense) {
        super(name, HP, attack, defense);
        skillList = new ArrayList<>();
    }

    //行为：用来遍历技能集合，展示技能信息
    public String showSkill() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < skillList.size(); i++) {
            sb.append(skillList.get(i));
            if (i < skillList.size() - 1) {
                sb.append(", ");
            }
        }
        return sb.toString();
    }
}
