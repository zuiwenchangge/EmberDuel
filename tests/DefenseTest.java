package com.it.zuiwen.ui;

import com.it.zuiwen.domain.Consumable;
import java.util.Random;

/** 固定坦克第一回合防御，第二回合按用例选择普通攻击或再次防御。 */
public class DefenseTest {
    private static void check(boolean ok,String message) {
        if(!ok)throw new AssertionError(message);
    }

    private static Duel guarded(){
        Duel d=new Duel("旅人",new int[]{6,10,4},new Random(1){
            public int nextInt(int bound){return bound==4?2:0;}
        },false);
        d.special=true;
        d.play(0);
        d.counter();
        d.advance();
        d.special=false;
        check(d.round==2 && d.enemy.defending && d.damage(0)==5,"第一回合防御未生效");
        return d;
    }

    private static void checkHealing(boolean food){
        Duel d=guarded();
        if(food){
            d.hero.HP-=20;
            d.hero.packageList.add(new Consumable("桃子",10));
            check(d.useFood(0)==10,"食物回血错误");
        } else {
            check(d.play(2)==0,"此用例应随机恢复 0 点");
        }
        d.counter();
        d.advance();
        System.out.println((food?"使用桃子":"生命汲取")+"后第三回合普攻预览 "+d.damage(0));
        check(!d.enemy.defending && d.damage(0)==10 && d.play(0)==10,"过期防御仍然减伤");
    }

    public static void main(String[] args){
        if(args.length>0){checkHealing(args[0].equals("food"));return;}
        checkHealing(false);
        checkHealing(true);
        for(int card=0;card<=1;card++){
            Duel d=guarded();
            int before=d.enemy.HP,expected=card==0?5:17;
            check(d.damage(card)==expected && d.play(card)==expected &&
                    d.enemy.HP==before-expected && !d.enemy.defending,"攻击应只减伤一次");
        }
        Duel d=guarded();
        d.hero.mp=0;
        d.hero.HP-=10;
        try {d.play(2);throw new AssertionError("蓝量不足应拒绝汲取");}
        catch(IllegalStateException expected){check(d.enemy.defending,"技能失败不应消耗防御");}
        try {d.useFood(0);throw new AssertionError("背包为空应拒绝使用");}
        catch(IllegalStateException expected){check(d.enemy.defending,"使用道具失败不应消耗防御");}
        d.hero.mp=10;
        d.special=true;
        d.play(2);
        check(!d.enemy.defending,"汲取应使旧防御到期");
        d.counter();
        d.advance();
        check(d.enemy.defending && d.play(0)==5,"再次防御应重新生效");
        System.out.println("PASS DefenseTest");
    }
}
