package com.it.zuiwen.ui;

import java.io.*;
import java.nio.file.*;
import java.util.Locale;

/** 单局旅途文件。只在用户明确选择的位置读写，不导出数据库、账号名或连接设置。 */
final class TravelFile {
    static final String EXT=".ember";
    private static final int MAGIC=0x45445452; // EDTR
    private static final int VERSION=1;
    private static final int LIMIT=1_048_576;
    private TravelFile(){}

    static Path extension(Path path){
        String leaf=path.getFileName().toString();
        return leaf.toLowerCase(Locale.ROOT).endsWith(EXT)?path:path.resolveSibling(leaf+EXT);
    }
    static void exportTo(Tower t,Path file)throws IOException{
        if(t==null||!t.duel.hero.isAlive())throw new IOException("该档没有可继续的旅途");
        byte[] bytes=SaveGame.capture(t,"").payload();
        file=extension(file).toAbsolutePath();
        Path tmp=Files.createTempFile(file.getParent(),".ember-",".tmp");
        try{
            try(var out=new DataOutputStream(Files.newOutputStream(tmp))){
                out.writeInt(MAGIC);out.writeInt(VERSION);out.writeInt(bytes.length);
                out.write(bytes);
            }
            // 不覆盖任何已有文件。若磁盘写入失败，也不会留下半个正式存档。
            Files.move(tmp,file);
        }finally{Files.deleteIfExists(tmp);}
    }
    static Tower read(Path file,String player)throws IOException{
        if(!Files.isRegularFile(file,LinkOption.NOFOLLOW_LINKS))throw new IOException("请选择普通旅途文件");
        try(var in=new DataInputStream(Files.newInputStream(file,LinkOption.NOFOLLOW_LINKS))){
            if(in.readInt()!=MAGIC)throw new Invalid("请选择从游戏导出的 .ember 旅途文件");
            if(in.readInt()!=VERSION)throw new Invalid("旅途版本不受支持，请检查游戏版本");
            int size=in.readInt();
            if(size<12||size>LIMIT)throw new Invalid("文件长度异常，请重新导出");
            byte[] payload=new byte[size];
            in.readFully(payload);
            if(in.read()!=-1)throw new Invalid("旅途文件包含多余内容");
            // 空账号为便携快照专用标记。正常数据库读档仍然严格检查所属账号。
            Tower t;
            try{t=SaveGame.restore("",payload);}
            catch(IOException|IllegalArgumentException|IndexOutOfBoundsException ex){
                throw new Invalid("文件校验失败或版本不兼容，请重新导出");
            }
            if(!t.duel.hero.isAlive())throw new Invalid("该旅途已经结束，无法导入");
            checkLimits(t);
            t.duel.hero.name=player;
            return t;
        }catch(EOFException e){throw new Invalid("旅途文件不完整，请重新导出");}
    }
    // 对外部文件额外核对配点、奇遇、三胜奖励和赏金可达的上限。
    private static void checkLimits(Tower t)throws Invalid{
        var d=t.duel;
        var h=d.hero;
        int n=d.wins;
        if(h.maxHP>d.kit.job.hp+200+50*n+30*(n/3)||h.attack>d.kit.job.atk+40+8*n+5*(n/3)
                ||h.defense>20+7*n+3*(n/3)||d.gold>80*n||d.seal&&n<2
                ||t.result().length()>256||d.taunt.length()>256||d.log.stream().anyMatch(x->x.length()>256))
            throw new Invalid("旅途数据异常，请检查文件来源");
    }
    static final class Invalid extends IOException {
        Invalid(String reason){super(reason);}
    }
}
