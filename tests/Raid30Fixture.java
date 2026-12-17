package com.it.zuiwen.ui;
import java.nio.file.*;
import java.util.*;
/** 仅用旧版 JAR 生成读档兼容性样本。 */
public class Raid30Fixture{
    public static void main(String[] args)throws Exception{
        var r=new Raid();r.rng.setSeed(123);r.depart();
        var out=new ArrayList<RaidAction>();r.route.actions(out);
        out.get(1).run().run();
        r.bag.add(new RaidItem("treasure","红 · 金冠","旧藏品",4,4000));
        r.bag.add(new RaidItem("sword","短剑","首击",2,350));
        Files.write(Path.of("build/raid30.fixture"),RaidCodec.encode(r));
    }
}
