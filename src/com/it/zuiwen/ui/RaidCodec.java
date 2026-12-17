package com.it.zuiwen.ui;

import java.io.*;
import java.util.*;
import java.util.zip.CRC32;

/** 仅用于当前账号的数据库快照。没有外部文件导入接口。 */
final class RaidCodec {
    private static final int FORMAT=0x52414901, MAX=16*1024*1024;
    private static final Set<Class<?>> TYPES=Set.of(Raid.class,RaidRoute.class,RaidFight.class,
            RaidItem.class,RaidKit.class,City.class,RaidZone.class,Rival.class,ArrayList.class,Random.class,Integer.class,Number.class,String.class);
    static byte[] encode(Raid state)throws IOException{
        var buffer=new ByteArrayOutputStream();
        try(var data=new DataOutputStream(buffer)){
            data.writeInt(FORMAT);
            try(var out=new ObjectOutputStream(data)){
                out.writeObject(state);
                out.flush();
                CRC32 crc=new CRC32();crc.update(buffer.toByteArray());
                data.writeInt((int)crc.getValue());
            }
        }
        if(buffer.size()>MAX)throw new IOException("仓库超出存储限制");
        return buffer.toByteArray();
    }
    static Raid decode(byte[] bytes)throws IOException{
        if(bytes==null||bytes.length<12||bytes.length>MAX)throw new IOException("快照长度异常");
        int n=bytes.length-4;
        var crc=new CRC32();crc.update(bytes,0,n);
        var data=new DataInputStream(new ByteArrayInputStream(bytes,0,n));
        if(data.readInt()!=FORMAT||(int)crc.getValue()!=java.nio.ByteBuffer.wrap(bytes,n,4).getInt())
            throw new IOException("存档版本或校验错误");
        try(var in=new ObjectInputStream(data)){
            in.setObjectInputFilter(info->{
                if(info.depth()>32||info.references()>2_000_000||info.arrayLength()>1_000_000)
                    return ObjectInputFilter.Status.REJECTED;
                Class<?> c=info.serialClass();
                if(c==null)return ObjectInputFilter.Status.UNDECIDED;
                if(c==Object[].class)return ObjectInputFilter.Status.ALLOWED;
                while(c.isArray())c=c.getComponentType();
                return c.isPrimitive()||TYPES.contains(c)?ObjectInputFilter.Status.ALLOWED:ObjectInputFilter.Status.REJECTED;
            });
            if(in.readObject() instanceof Raid r&&(!r.active||r.route!=null&&r.route.r==r)){
                if(r.city==null)r.city=new City();
                if(r.kit==null){
                    r.kit=new RaidKit();
                    if(r.route!=null){
                        if(r.route.zone!=null)r.route.zone.treasure=-1;
                        r.route.raise(0);
                    }
                }
                return r;
            }
            throw new IOException("远征记录不完整");
        }catch(ClassNotFoundException e){throw new IOException(e);}
    }
}
