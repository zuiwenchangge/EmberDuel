package com.it.zuiwen.ui;

import java.util.*;

/** 格子用位掩码表示。物品归属仍由背包和保险箱集合决定，格子本身不保存第二份物品。 */
final class RaidGrid {
    private RaidGrid(){}
    static int columns(int cap){
        return switch(cap){case 1,2,3->cap;case 4->2;case 6->3;case 12,16->4;case 20,25->5;case 30->6;default->throw new IllegalArgumentException("行囊尺寸异常");};
    }
    static int w(int size,boolean turned){
        int width=switch(size){case 6->3;case 4->2;default->size;};
        return turned?size/width:width;
    }
    static int mask(int cap,int pos,int width,int height){
        int cols=columns(cap);
        if(pos<0||pos>=cap||pos%cols+width>cols||pos+(height-1)*cols+width>cap)return 0;
        int bits=0;
        for(int row=0;row<height;row++)bits|=((1<<width)-1)<<(pos+row*cols);
        return bits;
    }
    static int shape(int cap,RaidItem i,int pos,boolean turn){
        int width=w(i.size,turn);
        return mask(cap,pos,width,i.size/width);
    }
    static int occupied(int cap,RaidItem i){return shape(cap,i,i.cell-1,i.turned);}
    static boolean fits(List<RaidItem> list,int cap,RaidItem extra){
        var all=new ArrayList<>(list);all.add(extra);
        return layout(all,cap,false,false);
    }
    static boolean canPack(List<RaidItem> list,int cap){
        return layout(list,cap,false,false);
    }
    static boolean arrange(Raid r,boolean compact){
        if(!r.active)return true;
        boolean a=layout(r.bag,r.bagSize,compact,true);
        boolean b=layout(r.safe,r.safeSize,compact,true);
        return a&&b;
    }
    private static boolean layout(List<RaidItem> list,int cap,boolean compact,boolean apply){
        if(list.isEmpty())return true;
        if(list.stream().mapToInt(i->i.size).sum()>cap)return false;
        var items=new ArrayList<>(list);
        items.sort(Comparator.comparingInt((RaidItem i)->i.size).reversed());
        int[] plan=new int[items.size()];
        int used=0;
        if(!compact){
            for(int n=0;n<items.size();n++){
                var item=items.get(n);
                int bits=occupied(cap,item);
                if(bits!=0&&(used&bits)==0){
                    plan[n]=item.turned?-item.cell:item.cell;
                    used|=bits;
                }
            }
        }
        if(!pack(items,cap,0,used,plan,new HashSet<>())){
            if(used==0)return false;
            Arrays.fill(plan,0);
            if(!pack(items,cap,0,0,plan,new HashSet<>()))return false;
        }
        if(apply)for(int n=0;n<items.size();n++){
            items.get(n).cell=Math.abs(plan[n]);
            items.get(n).turned=plan[n]<0;
        }
        return true;
    }
    // 同一深度已试过的占位不重复搜索，单格物品最后填入空隙。
    private static boolean pack(List<RaidItem> items,int cap,int n,int used,int[] plan,Set<Integer> failed){
        if(n==items.size())return true;
        if(plan[n]!=0)return pack(items,cap,n+1,used,plan,failed);
        if(failed.contains(used)||failed.size()>80000)return false;
        var item=items.get(n);
        for(int t=0;t<2;t++){
            if(t==1&&w(item.size,false)==w(item.size,true))break;
            for(int pos=0;pos<cap;pos++){
                int bits=shape(cap,item,pos,t!=0);
                if(bits==0||(bits&used)!=0)continue;
                plan[n]=t==0?pos+1:-pos-1;
                if(pack(items,cap,n+1,used|bits,plan,failed))return true;
                plan[n]=0;
                if(item.size==1)return false;
            }
        }
        failed.add(used);
        return false;
    }
    static RaidItem at(List<RaidItem> list,int cap,int cell){
        if(cell<0||cell>=cap)return null;
        for(var item:list)if((occupied(cap,item)&(1<<cell))!=0)return item;
        return null;
    }
    static boolean move(Raid r,long id,boolean safe,int pos,boolean turn){
        return place(r,id,safe,pos,turn,true);
    }
    static boolean place(Raid r,long id,boolean safe,int pos,boolean turn,boolean commit){
        if(!r.active||!r.route.inventoryAllowed())return false;
        var target=safe?r.safe:r.bag;
        int cap=safe?r.safeSize:r.bagSize;
        for(var from:List.of(r.bag,r.safe))for(var i:from){
            if(i.id!=id)continue;
            if(safe&&!i.protectable())return false;
            int bits=shape(cap,i,pos,turn);
            if(bits==0)return false;
            RaidItem swap=null;
            for(var other:target)if(other!=i&&(occupied(cap,other)&bits)!=0){
                if(swap!=null||occupied(cap,other)!=bits||from==r.safe&&!other.protectable())return false;
                swap=other;
            }
            if(!commit)return true;
            if(swap!=null){
                boolean rotated=w(swap.size,false)!=w(i.size,i.turned);
                if(shape(from==r.safe?r.safeSize:r.bagSize,swap,i.cell-1,rotated)!=occupied(from==r.safe?r.safeSize:r.bagSize,i))return false;
                swap.cell=i.cell;swap.turned=rotated;
                if(from!=target){from.set(from.indexOf(i),swap);target.set(target.indexOf(swap),i);}
            }else if(from!=target){from.remove(i);target.add(i);}
            i.cell=pos+1;i.turned=turn;
            return true;
        }
        return false;
    }
}
