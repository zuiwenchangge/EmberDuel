package com.it.zuiwen.ui;
import java.nio.file.*;
/** 用 3.1 发布包在独立目录生成兼容性样本。 */
public class Raid31Fixture {
    public static void main(String[] args)throws Exception{
        var r=new Raid();r.rng.setSeed(324);r.bank=3210;
        for(int m=0;m<3;m++)for(int t=0;t<7;t++)r.vault.add(RaidFind.treasure(t,m));
        r.depart();
        r.bag.add(RaidFind.treasure(5,0));r.bag.add(RaidFind.treasure(2,1));
        RaidGrid.arrange(r,true);
        Files.write(Path.of(args[0]),RaidCodec.encode(r));
    }
}
