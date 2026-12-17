package com.it.zuiwen.domain;

/** 背包中的一份食物。num 表示恢复量，重复物品各占一份。 */
public class Consumable {
    private String name;
    private int num;

    public Consumable() {}
    public Consumable(String name, int num) {
        this.name = name;
        this.num = num;
    }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getNum() { return num; }
    public void setNum(int num) { this.num = num; }
}
