package com.it.zuiwen.ui;

import com.it.zuiwen.db.SaveStore;
import com.it.zuiwen.domain.Consumable;
import java.io.*;
import java.util.Random;
import java.util.zip.CRC32;
import static com.it.zuiwen.ui.Loadout.*;

/** 版本化快照。只写游戏字段，不反序列化任意 Java 对象。 */
public final class SaveGame {
    private static final int LEGACY=0x454D1801,EXPEDITION=0x454D2101,ELEMENTS=0x454D2201,
            ORIGINAL=0x454D2301,FORMAT=0x454D2501;
    private SaveGame(){}
    static int range(int x,int min,int max)throws IOException{
        if(x<min||x>max)throw new IOException("存档数值异常");
        return x;
    }
    private static int items(Loadout kit,boolean active){
        int mask=0;
        for(Item item:Item.values())if(active?kit.active(item):kit.owns(item))mask|=1<<item.ordinal();
        return mask;
    }
    public static SaveStore.Data capture(Tower t){
        return capture(t,t.duel.hero.name);
    }
    static SaveStore.Data capture(Tower t,String owner){
        Duel d=t.duel;
        var h=d.hero;
        var b=new ByteArrayOutputStream();
        try(var out=new DataOutputStream(b)){
            out.writeInt(t.originalMap?ORIGINAL:FORMAT);out.writeUTF(owner);out.writeUTF(d.kit.job.name());out.writeLong(d.runSeed);
            out.writeInt(t.chapter());out.writeInt(t.floor());out.writeUTF(t.phase().name());
            for(int i=0;i<Tower.FLOORS;i++)out.writeInt(t.visited(i));
            out.writeUTF(t.result());out.writeInt(d.wins);
            out.writeInt(h.maxHP);out.writeInt(h.HP);out.writeInt(h.mp);out.writeInt(h.attack);out.writeInt(h.defense);
            out.writeInt(h.packageList.size());
            for(var food:h.packageList)out.writeByte(Duel.FOODS.indexOf(food.getName()));
            out.writeInt(items(d.kit,false));out.writeInt(items(d.kit,true));
            out.writeUTF(d.kit.standard(1).name());out.writeUTF(d.kit.standard(2).name());
            d.writeBattle(out);
            out.writeInt(t.legacyChapter);
            out.writeInt(d.gold);out.writeByte(d.sold);
            out.writeBoolean(d.seal);out.writeBoolean(d.revived);
            out.writeByte(d.eliteLoot==null?-1:d.eliteLoot.ordinal());
            for(Item item:Item.values())if(!item.relic())out.writeByte(d.kit.level(item));
            out.writeUTF(d.kit.style().name());d.effects.write(out);
            out.writeInt(t.classicThrough);out.writeBoolean(d.interrupted);
            int count=Math.min(12,d.log.size());
            out.writeInt(count);
            for(int i=d.log.size()-count;i<d.log.size();i++)out.writeUTF(d.log.get(i));
            var crc=new CRC32();crc.update(b.toByteArray());out.writeInt((int)crc.getValue());
        }catch(IOException e){throw new UncheckedIOException(e);}
        return new SaveStore.Data(d.kit.job.name(),t.chapter(),t.floor(),d.wins,b.toByteArray());
    }

    public static Tower restore(String player,byte[] payload)throws IOException{
        if(payload==null||payload.length<12||payload.length>1048576)throw new IOException("存档长度异常");
        var crc=new CRC32();crc.update(payload,0,payload.length-4);
        if((int)crc.getValue()!=java.nio.ByteBuffer.wrap(payload,payload.length-4,4).getInt())
            throw new IOException("存档校验失败");
        try(var in=new DataInputStream(new ByteArrayInputStream(payload,0,payload.length-4))){
            int version=in.readInt();
            boolean chapters=version==FORMAT||version==ORIGINAL;
            if((!chapters&&version!=ELEMENTS&&version!=EXPEDITION&&version!=LEGACY)||!player.equals(in.readUTF()))throw new IOException("版本或账号不匹配");
            Job job=Job.valueOf(in.readUTF());
            Tower t=new Tower(player,new int[]{20,0,0},new Random(0),job,in.readLong());
            t.originalMap=version!=FORMAT;
            Duel d=t.duel;
            int chapter=range(in.readInt(),1,10000),floor=range(in.readInt(),1,Tower.FLOORS);
            var phase=Tower.Phase.valueOf(in.readUTF());
            int[] path=new int[Tower.FLOORS];
            for(int i=0;i<path.length;i++)path[i]=in.readInt();
            String effect=in.readUTF();
            d.wins=range(in.readInt(),0,100000);
            var h=d.hero;
            h.maxHP=range(in.readInt(),job.hp,10000000);
            h.HP=range(in.readInt(),0,h.maxHP);h.mp=range(in.readInt(),0,h.maxMP);
            h.attack=range(in.readInt(),job.atk,2000000);h.defense=range(in.readInt(),0,2000000);
            int foods=range(in.readInt(),0,5*d.wins+2);
            for(int i=0;i<foods;i++){
                int id=range(in.readByte(),0,4);
                h.packageList.add(new Consumable(Duel.FOODS.get(id),(id+1)*10));
            }
            // 用原种子重建剩余掉落顺序，核对持有清单，再恢复主动卸下的空槽。
            for(int n=1;n<=Math.min(d.wins,15);n++)d.kit.collect(n,n%10==0);
            if(d.wins>15)d.kit.collect(d.wins,d.wins%10==0);
            int owned=in.readInt(),active=in.readInt();
            if(version!=LEGACY)for(Item item:Item.values()){
                if(item.ordinal()>=12&&(owned&(1<<item.ordinal()))!=0)d.kit.grant(item,false);
            }
            if(items(d.kit,false)!=owned)throw new IOException("物品清单异常");
            for(Item item:Item.values())if(!item.relic()&&d.kit.active(item))t.equip(item);
            for(Item item:Item.values())if(!item.relic()&&(active&(1<<item.ordinal()))!=0)t.equip(item);
            if(items(d.kit,true)!=active)throw new IOException("穿戴状态异常");
            for(int i=0;i<=2;i+=2){
                String skill=in.readUTF();
                int slot=job.skill(i).name().equals(skill)?i:i+1;
                if(!job.skill(slot).name().equals(skill))throw new IOException("技能异常");
                t.selectSkill(slot);
            }
            d.readBattle(in);
            if(version==LEGACY){
                t.legacyChapter=chapter;
                d.gold=d.wins*24+(d.wins/Tower.FLOORS)*(80-24);
            }
            else{
                t.legacyChapter=range(in.readInt(),0,chapter);
                d.gold=range(in.readInt(),0,10000000);d.sold=range(in.readByte(),0,31);
                d.seal=in.readBoolean();d.revived=in.readBoolean();
                int find=range(in.readByte(),-1,Item.values().length-1);
                if(find>=0){
                    d.eliteLoot=Item.values()[find];
                    if(find<12||!d.kit.owns(d.eliteLoot)||!d.elite()||d.enemy.isAlive())throw new IOException("掉落异常");
                    d.kit.restoreFind(d.eliteLoot);
                }
                for(Item item:Item.values())if(!item.relic()){
                    int level=range(in.readByte(),0,3);
                    for(int n=0;n<level;n++)d.kit.upgrade(item);
                }
            }
            if(version==ELEMENTS||chapters){
                t.attune(Style.valueOf(in.readUTF()));
                d.effects=Effects.read(in,d.kit.style());
                if(!d.effects.equals(Effects.NONE)&&(phase!=Tower.Phase.BATTLE||!d.hero.isAlive()||!d.enemy.isAlive()))
                    throw new IOException("无战斗时不可保留状态");
            }
            if(chapters){
                t.classicThrough=range(in.readInt(),0,chapter);
                d.interrupted=in.readBoolean();
                if(d.interrupted&&(phase!=Tower.Phase.BATTLE||d.foe!=Duel.DRAGON||d.round%3!=2||
                        !d.hero.isAlive()||!d.enemy.isAlive()))throw new IOException("聚能状态异常");
            }else{
                // 原版已有的同侧路径和钟王战必须按原规则完成，新章切入轮换。
                t.classicThrough=floor==1&&phase==Tower.Phase.MAP?chapter-1:chapter;
            }
            d.log.clear();
            int count=range(in.readInt(),0,12);
            for(int i=0;i<count;i++)d.log.add(in.readUTF());
            if(in.available()!=0)throw new IOException("多余字段");
            t.restore(chapter,floor-1,phase,path,effect);
            return t;
        }catch(IllegalArgumentException|IllegalStateException e){throw new IOException("存档数据无效",e);}
    }
    public static String stage(Tower t){
        var d=t.duel;
        return switch(t.phase()){
            case MAP -> "选择路线";
            case EVENT -> t.current().event().title;
            case RESULT -> "奇遇已完成";
            case BATTLE -> !d.hero.isAlive()?"旅途终结":d.rewardPending()?"待选三胜奖励":
                    !d.enemy.isAlive()?"战斗胜利":d.enemy.name+"  ·  第 "+d.round+" 回合";
        };
    }
}
